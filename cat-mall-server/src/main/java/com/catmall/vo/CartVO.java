package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartVO {
    private Long id;
    private Long userId;
    private Long productId;
    private Long skuId;
    private Integer quantity;
    private Integer selected;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private String skuSpec;
    private Integer stock;
    private Boolean available;
}
