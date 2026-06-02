package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SkuVO {
    private Long id;
    private String specValueIds;
    private String specValues;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private Integer stock;
    private Integer sales;
    private String image;
}
