package com.catmall.service;

import com.catmall.vo.CategoryVO;
import java.util.List;

public interface CategoryService {

    /**
     * List all categories in tree structure (parentId=0 for roots, children nested).
     */
    List<CategoryVO> listAll();
}
