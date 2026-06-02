package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.PageResult;
import com.catmall.common.Result;
import com.catmall.dto.OrderCreateDTO;
import com.catmall.entity.Order;
import com.catmall.service.OrderService;
import com.catmall.vo.OrderDetailVO;
import com.catmall.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@SaCheckLogin
public class OrderController {

    private final OrderService orderService;

    /**
     * Create an order.
     */
    @PostMapping
    public Result<Order> create(@RequestBody OrderCreateDTO orderCreateDTO) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Create order for user: {}", userId);
        Order order = orderService.create(userId, orderCreateDTO);
        return Result.ok(order);
    }

    /**
     * List user's orders with optional status filter and pagination.
     */
    @GetMapping
    public Result<PageResult<OrderVO>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get orders for user: {}, status: {}, page: {}, pageSize: {}", userId, status, page, pageSize);
        PageResult<OrderVO> result = orderService.listByUserId(userId, status, page, pageSize);
        return Result.ok(result);
    }

    /**
     * Get order detail.
     */
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get order detail for order: {}, user: {}", id, userId);
        OrderDetailVO detail = orderService.getDetail(id, userId);
        return Result.ok(detail);
    }

    /**
     * Cancel an order.
     */
    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Cancel order: {}, user: {}", id, userId);
        orderService.cancel(id, userId);
        return Result.ok();
    }

    /**
     * Confirm receipt of an order.
     */
    @PutMapping("/{id}/receive")
    public Result<?> receive(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Confirm receipt for order: {}, user: {}", id, userId);
        orderService.confirmReceive(id, userId);
        return Result.ok();
    }
}
