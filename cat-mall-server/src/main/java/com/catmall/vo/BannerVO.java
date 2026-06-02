package com.catmall.vo;

import lombok.Data;

@Data
public class BannerVO {
    private Long id;
    private String title;
    private String image;
    private String linkType;
    private String linkValue;
    private Integer sort;
}
