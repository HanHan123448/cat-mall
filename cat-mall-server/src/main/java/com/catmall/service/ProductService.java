package com.catmall.service;

import com.catmall.common.PageResult;
import com.catmall.dto.ProductQueryDTO;
import com.catmall.vo.ProductDetailVO;
import com.catmall.vo.ProductVO;

import java.util.List;

public interface ProductService {

    /**
     * Dynamic query with keyword LIKE, category filter, brand filter, sort.
     * Only status=1 products.
     */
    PageResult<ProductVO> queryList(ProductQueryDTO dto);

    /**
     * Hot products: is_hot=1, status=1, limit 10.
     */
    List<ProductVO> getHotList();

    /**
     * New products: is_new=1, status=1, limit 10.
     */
    List<ProductVO> getNewList();

    /**
     * Product detail with specs, spec values, SKUs, brand name, category name.
     */
    ProductDetailVO getDetail(Long id);
}
