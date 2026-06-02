package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.entity.Brand;
import com.catmall.entity.Product;
import com.catmall.mapper.BrandMapper;
import com.catmall.mapper.ProductMapper;
import com.catmall.service.BrandService;
import com.catmall.vo.BrandVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandMapper brandMapper;
    private final ProductMapper productMapper;

    @Override
    public List<BrandVO> listAll() {
        List<Brand> brands = brandMapper.selectList(
                new LambdaQueryWrapper<Brand>()
                        .eq(Brand::getIsShow, 1)
                        .orderByAsc(Brand::getSort));
        return brands.stream().map(b -> {
            BrandVO vo = new BrandVO();
            BeanUtil.copyProperties(b, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<BrandVO> getBrandsByCategory(Long categoryId) {
        // Find distinct brand_ids from products in this category with status=1
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getCategoryId, categoryId)
                        .eq(Product::getStatus, 1)
                        .select(Product::getBrandId));
        Set<Long> brandIds = products.stream()
                .map(Product::getBrandId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        if (brandIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Brand> brands = brandMapper.selectList(
                new LambdaQueryWrapper<Brand>()
                        .in(Brand::getId, brandIds)
                        .eq(Brand::getIsShow, 1)
                        .orderByAsc(Brand::getSort));
        return brands.stream().map(b -> {
            BrandVO vo = new BrandVO();
            BeanUtil.copyProperties(b, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
