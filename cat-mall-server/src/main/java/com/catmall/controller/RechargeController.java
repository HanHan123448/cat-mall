package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.Result;
import com.catmall.dto.RechargeApplyDTO;
import com.catmall.service.RechargeService;
import com.catmall.vo.RechargeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/recharge")
@RequiredArgsConstructor
@SaCheckLogin
public class RechargeController {

    private final RechargeService rechargeService;

    /**
     * Apply for a recharge.
     */
    @PostMapping("/apply")
    public Result<RechargeVO> apply(@RequestBody RechargeApplyDTO dto) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Recharge apply for user: {}, amount: {}", userId, dto.getAmount());
        RechargeVO rechargeVO = rechargeService.apply(userId, dto);
        return Result.ok(rechargeVO);
    }

    /**
     * List user's recharge records.
     */
    @GetMapping("/records")
    public Result<List<RechargeVO>> records() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get recharge records for user: {}", userId);
        List<RechargeVO> records = rechargeService.listRecords(userId);
        return Result.ok(records);
    }
}
