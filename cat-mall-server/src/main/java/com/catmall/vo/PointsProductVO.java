package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PointsProductVO {
    private Long id;
    private Long productId;
    private Integer pointsPrice;
    private BigDecimal cashPrice;
    private Integer stock;
    private Integer exchangeCount;
    private Integer sort;
    private String productName;
    private String productImage;
    private BigDecimal price;
}
