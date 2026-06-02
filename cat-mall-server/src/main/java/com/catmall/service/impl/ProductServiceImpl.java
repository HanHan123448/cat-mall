package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catmall.common.BusinessException;
import com.catmall.common.PageResult;
import com.catmall.dto.ProductQueryDTO;
import com.catmall.entity.*;
import com.catmall.mapper.*;
import com.catmall.service.ProductService;
import com.catmall.vo.ProductDetailVO;
import com.catmall.vo.ProductVO;
import com.catmall.vo.SpecVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductSpecMapper productSpecMapper;
    private final ProductSpecValueMapper productSpecValueMapper;
    private final ProductSkuMapper productSkuMapper;
    private final BrandMapper brandMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResult<ProductVO> queryList(ProductQueryDTO dto) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        // Keyword LIKE search on name, subtitle, keywords
        if (StringUtils.hasText(dto.getKeyword())) {
            String keyword = dto.getKeyword();
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getSubtitle, keyword)
                    .or().like(Product::getKeywords, keyword));
        }
        if (dto.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, dto.getCategoryId());
        }
        if (dto.getBrandId() != null) {
            wrapper.eq(Product::getBrandId, dto.getBrandId());
        }
        if (dto.getIsSeckill() != null) {
            wrapper.eq(Product::getIsSeckill, dto.getIsSeckill());
        }

        // Sort
        if ("sales".equals(dto.getSort())) {
            wrapper.orderByDesc(Product::getSales);
        } else if ("price_asc".equals(dto.getSort())) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("price_desc".equals(dto.getSort())) {
            wrapper.orderByDesc(Product::getPrice);
        } else {
            // comprehensive = default sort
            wrapper.orderByDesc(Product::getSort);
        }

        Page<Product> page = new Page<>(dto.getPage(), dto.getPageSize());
        Page<Product> result = productMapper.selectPage(page, wrapper);

        List<ProductVO> voList = result.getRecords().stream().map(p -> {
            ProductVO vo = new ProductVO();
            BeanUtil.copyProperties(p, vo);
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<ProductVO> getHotList() {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .eq(Product::getIsHot, 1)
                        .orderByDesc(Product::getSort)
                        .last("LIMIT 10"));
        return products.stream().map(p -> {
            ProductVO vo = new ProductVO();
            BeanUtil.copyProperties(p, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ProductVO> getNewList() {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .eq(Product::getIsNew, 1)
                        .orderByDesc(Product::getCreateTime)
                        .last("LIMIT 10"));
        return products.stream().map(p -> {
            ProductVO vo = new ProductVO();
            BeanUtil.copyProperties(p, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public ProductDetailVO getDetail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在");
        }

        ProductDetailVO vo = new ProductDetailVO();
        BeanUtil.copyProperties(product, vo);

        // Brand name
        if (product.getBrandId() != null) {
            Brand brand = brandMapper.selectById(product.getBrandId());
            if (brand != null) {
                vo.setBrandName(brand.getName());
            }
        }

        // Category name
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        // Specs with values
        List<ProductSpec> specs = productSpecMapper.selectList(
                new LambdaQueryWrapper<ProductSpec>()
                        .eq(ProductSpec::getProductId, id)
                        .orderByAsc(ProductSpec::getSort));
        List<SpecVO> specVOList = new ArrayList<>();
        for (ProductSpec spec : specs) {
            SpecVO specVO = new SpecVO();
            specVO.setId(spec.getId());
            specVO.setProductId(spec.getProductId());
            specVO.setName(spec.getName());
            specVO.setSort(spec.getSort());
            List<ProductSpecValue> values = productSpecValueMapper.selectList(
                    new LambdaQueryWrapper<ProductSpecValue>()
                            .eq(ProductSpecValue::getSpecId, spec.getId())
                            .orderByAsc(ProductSpecValue::getSort));
            specVO.setValues(values);
            specVOList.add(specVO);
        }
        vo.setSpecs(specVOList);

        // SKUs
        List<ProductSku> skus = productSkuMapper.selectList(
                new LambdaQueryWrapper<ProductSku>()
                        .eq(ProductSku::getProductId, id));
        vo.setSkus(skus);

        return vo;
    }
}
