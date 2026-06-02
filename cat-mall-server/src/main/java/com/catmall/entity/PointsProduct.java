package com.catmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_points_product")
public class PointsProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Integer pointsPrice;
    private BigDecimal cashPrice;
    private Integer stock;
    private Integer exchangeCount;
    @JsonProperty("sortOrder")
    private Integer sort;
    private Integer isShow;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
