package com.catmall.controller;

import com.catmall.common.Result;
import com.catmall.service.BrandService;
import com.catmall.vo.BrandVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    /**
     * List all visible brands ordered by sort.
     */
    @GetMapping
    public Result<List<BrandVO>> listAll() {
        log.info("Query all brands");
        List<BrandVO> brands = brandService.listAll();
        return Result.ok(brands);
    }
}
