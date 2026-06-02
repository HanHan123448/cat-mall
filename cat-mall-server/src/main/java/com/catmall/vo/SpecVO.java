package com.catmall.vo;

import com.catmall.entity.ProductSpecValue;
import lombok.Data;

import java.util.List;

@Data
public class SpecVO {
    private Long id;
    private Long productId;
    private String name;
    private Integer sort;
    private List<ProductSpecValue> values;
}
