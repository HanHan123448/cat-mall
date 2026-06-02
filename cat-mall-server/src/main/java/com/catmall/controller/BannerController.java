package com.catmall.controller;

import com.catmall.common.Result;
import com.catmall.service.BannerService;
import com.catmall.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    /**
     * List all visible banners ordered by sort.
     */
    @GetMapping
    public Result<List<BannerVO>> listAll() {
        log.info("Query all banners");
        List<BannerVO> banners = bannerService.listAll();
        return Result.ok(banners);
    }
}
