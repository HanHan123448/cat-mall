package com.catmall.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.PageResult;
import com.catmall.common.Result;
import com.catmall.dto.ProductQueryDTO;
import com.catmall.service.FootprintService;
import com.catmall.service.ProductService;
import com.catmall.vo.ProductDetailVO;
import com.catmall.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final FootprintService footprintService;

    /**
     * Query products with dynamic filters (no auth required).
     */
    @GetMapping
    public Result<PageResult<ProductVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer isSeckill) {
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setPageSize(pageSize);
        queryDTO.setKeyword(keyword);
        queryDTO.setCategoryId(categoryId);
        queryDTO.setBrandId(brandId);
        queryDTO.setSort(sort);
        queryDTO.setIsSeckill(isSeckill);

        log.info("Query products: page={}, pageSize={}, keyword={}, categoryId={}, brandId={}, sort={}, isSeckill={}",
                page, pageSize, keyword, categoryId, brandId, sort, isSeckill);
        PageResult<ProductVO> result = productService.queryList(queryDTO);
        return Result.ok(result);
    }

    /**
     * Get hot products (no auth required).
     */
    @GetMapping("/hot")
    public Result<List<ProductVO>> hot() {
        log.info("Query hot products");
        List<ProductVO> hotList = productService.getHotList();
        return Result.ok(hotList);
    }

    /**
     * Get new products (no auth required).
     */
    @GetMapping("/new")
    public Result<List<ProductVO>> newProducts() {
        log.info("Query new products");
        List<ProductVO> newList = productService.getNewList();
        return Result.ok(newList);
    }

    /**
     * Get product detail (no auth required, optionally record footprint).
     */
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        log.info("Query product detail for id: {}", id);
        ProductDetailVO detail = productService.getDetail(id);

        // Optionally record footprint if user is logged in
        try {
            long userId = StpUtil.getLoginIdAsLong();
            footprintService.add(userId, id);
        } catch (Exception ignored) {
            // user not logged in, skip footprint
        }

        return Result.ok(detail);
    }
}
