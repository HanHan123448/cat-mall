package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.Result;
import com.catmall.dto.CartAddDTO;
import com.catmall.dto.CartUpdateDTO;
import com.catmall.service.CartService;
import com.catmall.vo.CartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@SaCheckLogin
public class CartController {

    private final CartService cartService;

    /**
     * List cart items for current user.
     */
    @GetMapping
    public Result<List<CartVO>> list() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get cart for user: {}", userId);
        List<CartVO> cartItems = cartService.listByUserId(userId);
        return Result.ok(cartItems);
    }

    /**
     * Add item to cart.
     */
    @PostMapping
    public Result<?> add(@RequestBody CartAddDTO cartAddDTO) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Add to cart for user: {}, skuId: {}", userId, cartAddDTO.getSkuId());
        cartService.add(userId, cartAddDTO);
        return Result.ok();
    }

    /**
     * Update cart item quantity/selection.
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody CartUpdateDTO cartUpdateDTO) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Update cart item {} for user: {}", id, userId);
        cartService.updateItem(id, userId, cartUpdateDTO);
        return Result.ok();
    }

    /**
     * Delete a cart item.
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Delete cart item {} for user: {}", id, userId);
        cartService.deleteItem(id, userId);
        return Result.ok();
    }

    /**
     * Clear the entire cart.
     */
    @DeleteMapping
    public Result<?> clearCart() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Clear cart for user: {}", userId);
        cartService.clearCart(userId);
        return Result.ok();
    }

    /**
     * Select or deselect all cart items.
     */
    @PutMapping("/select-all")
    public Result<?> selectAll(@RequestParam Boolean selected) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Select all cart items for user: {}, selected: {}", userId, selected);
        cartService.selectAll(userId, selected);
        return Result.ok();
    }
}
