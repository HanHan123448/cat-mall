package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RechargeVO {
    private Long id;
    private String rechargeNo;
    private Long userId;
    private BigDecimal amount;
    private Integer bonusPoints;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
