package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductVO {
    private Long id;
    private Long categoryId;
    private Long brandId;
    private String name;
    private String subtitle;
    private String mainImage;
    private String images;
    private String detail;
    private BigDecimal price;
    private BigDecimal vipPrice;
    private BigDecimal costPrice;
    private Integer stock;
    private Integer sales;
    private BigDecimal freight;
    private String keywords;
    private Integer isHot;
    private Integer isNew;
    private Integer isSeckill;
    private BigDecimal seckillPrice;
    private LocalDateTime seckillStartTime;
    private LocalDateTime seckillEndTime;
    private Integer status;
    private Integer sort;
}
