package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catmall.common.BusinessException;
import com.catmall.common.PageResult;
import com.catmall.common.constant.OrderStatusEnum;
import com.catmall.dto.OrderCreateDTO;
import com.catmall.dto.OrderItemDTO;
import com.catmall.entity.*;
import com.catmall.mapper.*;
import com.catmall.service.OrderService;
import com.catmall.utils.OrderNoGenerator;
import com.catmall.vo.OrderDetailVO;
import com.catmall.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderLogMapper orderLogMapper;
    private final CartMapper cartMapper;
    private final AddressMapper addressMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public Order create(Long userId, OrderCreateDTO dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("订单商品不能为空");
        }

        // Validate address
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址不存在");
        }

        // Snapshot address as readable string
        String addressJson = String.format("%s %s %s%s%s%s",
                address.getReceiverName(),
                address.getPhone(),
                address.getProvince() != null ? address.getProvince() : "",
                address.getCity() != null ? address.getCity() : "",
                address.getDistrict() != null ? address.getDistrict() : "",
                address.getDetail() != null ? address.getDetail() : "");

        // Calculate totals and validate stock
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal freight = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemDTO itemDTO : dto.getItems()) {
            Product product = productMapper.selectById(itemDTO.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品已下架");
            }

            ProductSku sku = null;
            if (itemDTO.getSkuId() != null && itemDTO.getSkuId() > 0) {
                sku = productSkuMapper.selectById(itemDTO.getSkuId());
                if (sku == null) {
                    throw new BusinessException("SKU不存在");
                }
                if (sku.getStock() < itemDTO.getQuantity()) {
                    throw new BusinessException("商品库存不足");
                }
            } else {
                if (product.getStock() < itemDTO.getQuantity()) {
                    throw new BusinessException("商品库存不足");
                }
            }

            BigDecimal price = (sku != null && sku.getPrice() != null) ? sku.getPrice() : product.getPrice();
            BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(itemDTO.getProductId());
            orderItem.setSkuId(itemDTO.getSkuId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setSkuSpec(sku != null ? sku.getSpecValues() : "");
            orderItem.setPrice(price);
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setTotalPrice(itemTotal);
            orderItems.add(orderItem);

            totalAmount = totalAmount.add(itemTotal);
            if (product.getFreight() != null) {
                freight = freight.add(product.getFreight());
            }
        }

        // Create order
        Order order = new Order();
        order.setOrderNo(OrderNoGenerator.generate());
        order.setUserId(userId);
        order.setAddressSnapshot(addressJson);
        order.setTotalAmount(totalAmount);
        order.setFreight(freight);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setBalancePay(BigDecimal.ZERO);
        order.setWechatPay(BigDecimal.ZERO);
        order.setPayAmount(totalAmount.add(freight));
        order.setStatus(OrderStatusEnum.PENDING_PAY);
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        // Create order items
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // Deduct stock
        for (OrderItemDTO itemDTO : dto.getItems()) {
            if (itemDTO.getSkuId() != null && itemDTO.getSkuId() > 0) {
                ProductSku sku = productSkuMapper.selectById(itemDTO.getSkuId());
                sku.setStock(sku.getStock() - itemDTO.getQuantity());
                sku.setSales(sku.getSales() != null ? sku.getSales() + itemDTO.getQuantity() : itemDTO.getQuantity());
                productSkuMapper.updateById(sku);
            }
            // Also deduct product-level stock
            Product product = productMapper.selectById(itemDTO.getProductId());
            product.setStock(product.getStock() - itemDTO.getQuantity());
            product.setSales(product.getSales() != null ? product.getSales() + itemDTO.getQuantity() : itemDTO.getQuantity());
            productMapper.updateById(product);
        }

        // Create order log
        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(order.getId());
        orderLog.setFromStatus(0);
        orderLog.setToStatus(OrderStatusEnum.PENDING_PAY);
        orderLog.setOperator("用户");
        orderLog.setRemark("创建订单");
        orderLogMapper.insert(orderLog);

        // Clear cart selected items: remove items that were ordered
        List<Long> orderedSkuIds = dto.getItems().stream()
                .map(OrderItemDTO::getSkuId).collect(Collectors.toList());
        if (!orderedSkuIds.isEmpty()) {
            cartMapper.delete(
                    new LambdaQueryWrapper<Cart>()
                            .eq(Cart::getUserId, userId)
                            .in(Cart::getSkuId, orderedSkuIds));
        }

        log.info("Order created: userId={}, orderNo={}, amount={}", userId, order.getOrderNo(), order.getPayAmount());
        return order;
    }

    @Override
    public PageResult<OrderVO> listByUserId(Long userId, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId);
        if (status != null && status > 0) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = new Page<>(page, pageSize);
        Page<Order> result = orderMapper.selectPage(orderPage, wrapper);

        List<OrderVO> voList = result.getRecords().stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtil.copyProperties(order, vo);
            vo.setStatusName(OrderStatusEnum.getName(order.getStatus()));
            // Load items
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            vo.setItems(items);
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public OrderDetailVO getDetail(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }

        OrderDetailVO vo = new OrderDetailVO();
        BeanUtil.copyProperties(order, vo);
        vo.setStatusName(OrderStatusEnum.getName(order.getStatus()));

        // Items
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        vo.setItems(items);

        // Logs
        List<OrderLog> logs = orderLogMapper.selectList(
                new LambdaQueryWrapper<OrderLog>()
                        .eq(OrderLog::getOrderId, orderId)
                        .orderByAsc(OrderLog::getCreateTime));
        vo.setLogs(logs);

        return vo;
    }

    @Override
    @Transactional
    public void cancel(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != OrderStatusEnum.PENDING_PAY) {
            throw new BusinessException("当前状态不允许取消");
        }

        // Restore stock
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            if (item.getSkuId() != null && item.getSkuId() > 0) {
                ProductSku sku = productSkuMapper.selectById(item.getSkuId());
                if (sku != null) {
                    sku.setStock(sku.getStock() + item.getQuantity());
                    sku.setSales(sku.getSales() != null ? sku.getSales() - item.getQuantity() : 0);
                    productSkuMapper.updateById(sku);
                }
            }
            // Also restore product-level stock
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSales(product.getSales() != null ? product.getSales() - item.getQuantity() : 0);
                productMapper.updateById(product);
            }
        }

        // Balance is only deducted at payment confirmation time (callback for combo,
        // immediately for pure-balance which goes straight to PENDING_DELIVER and
        // cannot be cancelled). For cancellable PENDING_PAY orders, no deduction
        // has happened yet, so no refund is needed.

        int fromStatus = order.getStatus();
        order.setStatus(OrderStatusEnum.CANCELLED);
        orderMapper.updateById(order);

        // Order log
        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(orderId);
        orderLog.setFromStatus(fromStatus);
        orderLog.setToStatus(OrderStatusEnum.CANCELLED);
        orderLog.setOperator("用户");
        orderLog.setRemark("取消订单");
        orderLogMapper.insert(orderLog);

        log.info("Order {} cancelled by user {}", orderId, userId);
    }

    @Override
    public void confirmReceive(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != OrderStatusEnum.PENDING_RECEIVE) {
            throw new BusinessException("当前状态不允许确认收货");
        }

        int fromStatus = order.getStatus();
        order.setStatus(OrderStatusEnum.PENDING_COMMENT);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);

        OrderLog orderLog = new OrderLog();
        orderLog.setOrderId(orderId);
        orderLog.setFromStatus(fromStatus);
        orderLog.setToStatus(OrderStatusEnum.PENDING_COMMENT);
        orderLog.setOperator("用户");
        orderLog.setRemark("确认收货");
        orderLogMapper.insert(orderLog);

        log.info("Order {} confirmed received by user {}", orderId, userId);
    }
}
