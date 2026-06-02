package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.PageResult;
import com.catmall.common.Result;
import com.catmall.dto.PointsExchangeDTO;
import com.catmall.service.PointsService;
import com.catmall.vo.PointsProductVO;
import com.catmall.vo.PointsRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;

    /**
     * List points products for browsing (no auth required).
     */
    @GetMapping("/products")
    public Result<PageResult<PointsProductVO>> listProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        log.info("Query points products: page={}, pageSize={}", page, pageSize);
        PageResult<PointsProductVO> result = pointsService.listProducts(page, pageSize);
        return Result.ok(result);
    }

    /**
     * Get points product detail (no auth required).
     */
    @GetMapping("/products/{id}")
    public Result<PointsProductVO> productDetail(@PathVariable Long id) {
        log.info("Query points product detail for id: {}", id);
        PointsProductVO product = pointsService.getProductDetail(id);
        return Result.ok(product);
    }

    /**
     * Exchange a points product.
     */
    @PostMapping("/exchange")
    @SaCheckLogin
    public Result<?> exchange(@RequestBody PointsExchangeDTO dto) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Exchange points product {} for user: {}", dto.getProductId(), userId);
        pointsService.exchange(userId, dto);
        return Result.ok();
    }

    /**
     * List user's points records.
     */
    @GetMapping("/records")
    @SaCheckLogin
    public Result<List<PointsRecordVO>> records() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get points records for user: {}", userId);
        List<PointsRecordVO> records = pointsService.listRecords(userId);
        return Result.ok(records);
    }
}
