package com.catmall.vo;

import com.catmall.entity.ProductSku;
import com.catmall.entity.ProductSpec;
import com.catmall.entity.ProductSpecValue;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDetailVO extends ProductVO {
    private String brandName;
    private String categoryName;
    private List<SpecVO> specs;
    private List<ProductSku> skus;
}
