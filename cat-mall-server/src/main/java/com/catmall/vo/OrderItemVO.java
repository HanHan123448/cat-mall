package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItemVO {
    private Long id;
    private Long productId;
    private Long skuId;
    private String productName;
    private String productImage;
    private String skuSpec;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;
}
