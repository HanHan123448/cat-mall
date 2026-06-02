package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.common.BusinessException;
import com.catmall.common.constant.OrderStatusEnum;
import com.catmall.common.constant.PaymentStatusEnum;
import com.catmall.common.constant.PointsTypeEnum;
import com.catmall.entity.*;
import com.catmall.mapper.*;
import com.catmall.service.PaymentService;
import com.catmall.utils.OrderNoGenerator;
import com.catmall.vo.PaymentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final OrderLogMapper orderLogMapper;
    private final UserMapper userMapper;
    private final PointsRecordMapper pointsRecordMapper;

    @Override
    @Transactional
    public PaymentVO createPayment(Long orderId, Long userId, BigDecimal balanceAmount) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != OrderStatusEnum.PENDING_PAY) {
            throw new BusinessException("订单状态不正确，无法支付");
        }

        BigDecimal totalAmount = order.getPayAmount();
        BigDecimal balancePay = BigDecimal.ZERO;
        BigDecimal wechatPay = totalAmount;

        // Validate and track balance usage (deduct later for combo payments)
        if (balanceAmount != null && balanceAmount.compareTo(BigDecimal.ZERO) > 0) {
            User user = userMapper.selectById(userId);
            if (user.getBalance().compareTo(balanceAmount) < 0) {
                throw new BusinessException("余额不足");
            }
            // Cap balance usage at the total order amount
            if (balanceAmount.compareTo(totalAmount) > 0) {
                balanceAmount = totalAmount;
            }
            balancePay = balanceAmount;
            wechatPay = totalAmount.subtract(balanceAmount);

            // Only deduct balance immediately for pure balance payments
            if (wechatPay.compareTo(BigDecimal.ZERO) == 0) {
                user.setBalance(user.getBalance().subtract(balanceAmount));
                userMapper.updateById(user);
            }
        }

        // Create payment record
        Payment payment = new Payment();
        payment.setPaymentNo(OrderNoGenerator.generate());
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(totalAmount);
        if (balancePay.compareTo(BigDecimal.ZERO) > 0 && wechatPay.compareTo(BigDecimal.ZERO) > 0) {
            payment.setPayMethod("combo");
        } else if (balancePay.compareTo(BigDecimal.ZERO) > 0) {
            payment.setPayMethod("balance");
        } else {
            payment.setPayMethod("wechat");
        }

        boolean fullyPaidByBalance = wechatPay.compareTo(BigDecimal.ZERO) == 0;

        if (fullyPaidByBalance) {
            // Pure balance payment: complete immediately
            payment.setStatus(PaymentStatusEnum.SUCCESS);
            payment.setPayTime(LocalDateTime.now());
            paymentMapper.insert(payment);

            order.setBalancePay(balancePay);
            order.setWechatPay(BigDecimal.ZERO);
            order.setPayAmount(totalAmount);
            order.setStatus(OrderStatusEnum.PENDING_DELIVER);
            order.setPayTime(LocalDateTime.now());
            orderMapper.updateById(order);

            OrderLog orderLog = new OrderLog();
            orderLog.setOrderId(orderId);
            orderLog.setFromStatus(OrderStatusEnum.PENDING_PAY);
            orderLog.setToStatus(OrderStatusEnum.PENDING_DELIVER);
            orderLog.setOperator("系统");
            orderLog.setRemark("余额支付成功");
            orderLogMapper.insert(orderLog);

            int pointsEarned = totalAmount.intValue();
            if (pointsEarned > 0) {
                User user2 = userMapper.selectById(userId);
                user2.setPoints(user2.getPoints() != null ? user2.getPoints() + pointsEarned : pointsEarned);
                user2.setTotalPointsEarned(user2.getTotalPointsEarned() != null ? user2.getTotalPointsEarned() + pointsEarned : pointsEarned);
                userMapper.updateById(user2);

                PointsRecord pointsRecord = new PointsRecord();
                pointsRecord.setUserId(userId);
                pointsRecord.setType(PointsTypeEnum.ORDER);
                pointsRecord.setAmount(pointsEarned);
                pointsRecord.setBalance(user2.getPoints());
                pointsRecord.setOrderId(orderId);
                pointsRecord.setRemark("购物积分");
                pointsRecordMapper.insert(pointsRecord);
            }
        } else {
            // WeChat payment needed: set PENDING, callback will complete
            payment.setTransactionId("mock_txn_" + IdUtil.fastSimpleUUID());
            payment.setStatus(PaymentStatusEnum.PENDING);
            paymentMapper.insert(payment);

            order.setBalancePay(balancePay);
            order.setWechatPay(wechatPay);
            order.setPayAmount(totalAmount);
            orderMapper.updateById(order);
        }

        log.info("Payment created: paymentNo={}, orderId={}, total={}, balancePay={}, wechatPay={}, fullyPaidByBalance={}",
                payment.getPaymentNo(), orderId, totalAmount, balancePay, wechatPay, fullyPaidByBalance);

        PaymentVO vo = new PaymentVO();
        BeanUtil.copyProperties(payment, vo);
        return vo;
    }

    @Override
    @Transactional
    public void handleCallback(String paymentNo) {
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>().eq(Payment::getPaymentNo, paymentNo));
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        // Idempotent: already processed
        if (payment.getStatus() == PaymentStatusEnum.SUCCESS) {
            log.info("Payment {} already processed, skipping", paymentNo);
            return;
        }

        // Update payment
        payment.setStatus(PaymentStatusEnum.SUCCESS);
        payment.setPayTime(LocalDateTime.now());
        paymentMapper.updateById(payment);

        // Update order
        Order order = orderMapper.selectById(payment.getOrderId());
        if (order != null && order.getStatus() == OrderStatusEnum.PENDING_PAY) {
            // Deduct balance now for combo payments (was deferred)
            if (order.getBalancePay() != null && order.getBalancePay().compareTo(BigDecimal.ZERO) > 0) {
                User user = userMapper.selectById(order.getUserId());
                if (user != null) {
                    if (user.getBalance().compareTo(order.getBalancePay()) < 0) {
                        log.warn("Insufficient balance at callback for order {}", order.getId());
                        throw new BusinessException("余额不足，支付失败");
                    }
                    user.setBalance(user.getBalance().subtract(order.getBalancePay()));
                    userMapper.updateById(user);
                }
            }

            order.setStatus(OrderStatusEnum.PENDING_DELIVER);
            order.setPayTime(LocalDateTime.now());
            orderMapper.updateById(order);

            OrderLog orderLog = new OrderLog();
            orderLog.setOrderId(order.getId());
            orderLog.setFromStatus(OrderStatusEnum.PENDING_PAY);
            orderLog.setToStatus(OrderStatusEnum.PENDING_DELIVER);
            orderLog.setOperator("系统");
            orderLog.setRemark("微信支付成功");
            orderLogMapper.insert(orderLog);

            // Add points for order (1 yuan = 1 point)
            int pointsEarned = payment.getAmount().intValue();
            if (pointsEarned > 0) {
                User user = userMapper.selectById(order.getUserId());
                if (user != null) {
                    user.setPoints(user.getPoints() != null ? user.getPoints() + pointsEarned : pointsEarned);
                    user.setTotalPointsEarned(user.getTotalPointsEarned() != null ? user.getTotalPointsEarned() + pointsEarned : pointsEarned);
                    userMapper.updateById(user);

                    PointsRecord pointsRecord = new PointsRecord();
                    pointsRecord.setUserId(order.getUserId());
                    pointsRecord.setType(PointsTypeEnum.ORDER);
                    pointsRecord.setAmount(pointsEarned);
                    pointsRecord.setBalance(user.getPoints());
                    pointsRecord.setOrderId(order.getId());
                    pointsRecord.setRemark("购物积分");
                    pointsRecordMapper.insert(pointsRecord);
                }
            }
        }

        log.info("Payment callback processed: paymentNo={}", paymentNo);
    }

    @Override
    public PaymentVO getPaymentStatus(Long orderId) {
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>().eq(Payment::getOrderId, orderId));
        if (payment == null) {
            return null;
        }
        PaymentVO vo = new PaymentVO();
        BeanUtil.copyProperties(payment, vo);
        return vo;
    }
}
