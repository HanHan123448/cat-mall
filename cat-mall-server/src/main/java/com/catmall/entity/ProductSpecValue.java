package com.catmall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_product_spec_value")
public class ProductSpecValue {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long specId;
    private String value;
    private Integer sort;
}
