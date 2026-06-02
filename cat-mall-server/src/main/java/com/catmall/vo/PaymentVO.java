package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentVO {
    private Long id;
    private String paymentNo;
    private Long orderId;
    private Long userId;
    private BigDecimal amount;
    private String payMethod;
    private Integer status;
    private String transactionId;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
}
