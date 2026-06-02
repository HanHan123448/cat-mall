package com.catmall.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderCreateDTO {
    private Long addressId;
    private List<OrderItemDTO> items;
    private String remark;
}
