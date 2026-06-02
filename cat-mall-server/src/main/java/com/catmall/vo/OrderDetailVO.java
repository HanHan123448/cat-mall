package com.catmall.vo;

import com.catmall.entity.OrderItem;
import com.catmall.entity.OrderLog;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrderDetailVO extends OrderVO {
    private String addressSnapshot;
    private BigDecimal balancePay;
    private BigDecimal wechatPay;
    private String remark;
    private List<OrderLog> logs;
}
