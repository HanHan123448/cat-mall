package com.catmall.dto;

import lombok.Data;

@Data
public class PointsExchangeDTO {
    private Long productId;
    private Long addressId;
    private Integer quantity;
}
