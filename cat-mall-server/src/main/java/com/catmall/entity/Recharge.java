package com.catmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_recharge")
public class Recharge {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String rechargeNo;
    private Long userId;
    private BigDecimal amount;
    private Integer bonusPoints;
    private Integer status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
