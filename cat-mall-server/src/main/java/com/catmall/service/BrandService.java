package com.catmall.service;

import com.catmall.vo.BrandVO;
import java.util.List;

public interface BrandService {

    /**
     * List all visible brands ordered by sort.
     */
    List<BrandVO> listAll();

    /**
     * Get brands that have products under the given category.
     */
    List<BrandVO> getBrandsByCategory(Long categoryId);
}
