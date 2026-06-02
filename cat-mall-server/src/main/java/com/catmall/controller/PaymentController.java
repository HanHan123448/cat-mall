package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.Result;
import com.catmall.service.PaymentService;
import com.catmall.vo.PaymentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Create payment for an order.
     */
    @PostMapping("/create")
    @SaCheckLogin
    public Result<PaymentVO> create(@RequestBody Map<String, Object> body) {
        long userId = StpUtil.getLoginIdAsLong();
        Long orderId = Long.valueOf(body.get("orderId").toString());
        BigDecimal balanceAmount = new BigDecimal(body.get("balanceAmount").toString());
        log.info("Create payment for order: {}, user: {}, balanceAmount: {}", orderId, userId, balanceAmount);
        PaymentVO paymentVO = paymentService.createPayment(orderId, userId, balanceAmount);
        return Result.ok(paymentVO);
    }

    /**
     * Handle WeChat payment callback (no auth required).
     */
    @PostMapping("/callback")
    public Result<?> callback(@RequestBody Map<String, String> body) {
        String paymentNo = body.get("paymentNo");
        log.info("Payment callback for paymentNo: {}", paymentNo);
        paymentService.handleCallback(paymentNo);
        return Result.ok();
    }

    /**
     * Get payment status for an order.
     */
    @GetMapping("/{orderId}/status")
    @SaCheckLogin
    public Result<PaymentVO> status(@PathVariable Long orderId) {
        log.info("Get payment status for order: {}", orderId);
        PaymentVO paymentVO = paymentService.getPaymentStatus(orderId);
        return Result.ok(paymentVO);
    }
}
