package com.catmall.controller;

import com.catmall.common.Result;
import com.catmall.service.BrandService;
import com.catmall.service.CategoryService;
import com.catmall.vo.BrandVO;
import com.catmall.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final BrandService brandService;

    /**
     * List all categories in tree structure.
     */
    @GetMapping
    public Result<List<CategoryVO>> listAll() {
        log.info("Query all categories");
        List<CategoryVO> categories = categoryService.listAll();
        return Result.ok(categories);
    }

    /**
     * Get brands under a specific category.
     */
    @GetMapping("/{id}/brands")
    public Result<List<BrandVO>> getBrandsByCategory(@PathVariable Long id) {
        log.info("Query brands for category id: {}", id);
        List<BrandVO> brands = brandService.getBrandsByCategory(id);
        return Result.ok(brands);
    }
}
