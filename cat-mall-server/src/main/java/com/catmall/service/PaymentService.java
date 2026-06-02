package com.catmall.service;

import com.catmall.vo.PaymentVO;
import java.math.BigDecimal;

public interface PaymentService {

    /**
     * Create payment: validate order status, deduct balance first,
     * create payment record with combo method, mock WeChat Pay success.
     */
    PaymentVO createPayment(Long orderId, Long userId, BigDecimal balanceAmount);

    /**
     * Handle WeChat payment callback. Idempotent: check status first.
     */
    void handleCallback(String paymentNo);

    PaymentVO getPaymentStatus(Long orderId);
}
