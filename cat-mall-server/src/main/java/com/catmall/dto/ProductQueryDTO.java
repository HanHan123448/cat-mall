package com.catmall.dto;

import lombok.Data;

@Data
public class ProductQueryDTO {
    private int page = 1;
    private int pageSize = 10;
    private String keyword;
    private Long categoryId;
    private Long brandId;
    private String sort; // comprehensive, sales, price_asc, price_desc
    private Integer isSeckill;
}
