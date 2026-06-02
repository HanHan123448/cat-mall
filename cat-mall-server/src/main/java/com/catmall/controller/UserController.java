package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.catmall.common.Result;
import com.catmall.dto.AddressDTO;
import com.catmall.entity.Address;
import com.catmall.entity.User;
import com.catmall.service.AddressService;
import com.catmall.service.CheckinService;
import com.catmall.service.FavoriteService;
import com.catmall.service.FootprintService;
import com.catmall.service.UserService;
import com.catmall.vo.AddressVO;
import com.catmall.vo.CheckinVO;
import com.catmall.vo.FavoriteVO;
import com.catmall.vo.FootprintVO;
import com.catmall.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@SaCheckLogin
public class UserController {

    private final UserService userService;
    private final CheckinService checkinService;
    private final AddressService addressService;
    private final FavoriteService favoriteService;
    private final FootprintService footprintService;

    /**
     * Get current user profile.
     */
    @GetMapping("/profile")
    public Result<UserVO> profile() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get profile for user: {}", userId);
        UserVO userVO = userService.getUserVO(userId);
        return Result.ok(userVO);
    }

    /**
     * Update current user profile.
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User updateData) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Update profile for user: {}", userId);
        userService.updateProfile(userId, updateData);
        return Result.ok();
    }

    /**
     * Daily checkin.
     */
    @PostMapping("/checkin")
    public Result<CheckinVO> checkin() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("User checkin: {}", userId);
        CheckinVO checkinVO = checkinService.checkin(userId);
        return Result.ok(checkinVO);
    }

    /**
     * Get today's checkin status.
     */
    @GetMapping("/checkin/status")
    public Result<CheckinVO> checkinStatus() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get checkin status for user: {}", userId);
        CheckinVO checkinVO = checkinService.getStatus(userId);
        return Result.ok(checkinVO);
    }

    /**
     * List user's addresses.
     */
    @GetMapping("/addresses")
    public Result<List<AddressVO>> addresses() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get addresses for user: {}", userId);
        List<AddressVO> addresses = addressService.listByUserId(userId);
        return Result.ok(addresses);
    }

    /**
     * Get single address detail.
     */
    @GetMapping("/addresses/{id}")
    public Result<AddressVO> addressDetail(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get address {} for user: {}", id, userId);
        AddressVO address = addressService.getDetail(id, userId);
        return Result.ok(address);
    }

    /**
     * Add a new address.
     */
    @PostMapping("/addresses")
    public Result<Address> addAddress(@RequestBody AddressDTO addressDTO) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Add address for user: {}", userId);
        Address address = addressService.add(userId, addressDTO);
        return Result.ok(address);
    }

    /**
     * Update an address.
     */
    @PutMapping("/addresses/{id}")
    public Result<?> updateAddress(@PathVariable Long id, @RequestBody AddressDTO addressDTO) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Update address {} for user: {}", id, userId);
        addressService.update(id, userId, addressDTO);
        return Result.ok();
    }

    /**
     * Delete an address.
     */
    @DeleteMapping("/addresses/{id}")
    public Result<?> deleteAddress(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Delete address {} for user: {}", id, userId);
        addressService.delete(id, userId);
        return Result.ok();
    }

    /**
     * Set an address as default.
     */
    @PutMapping("/addresses/{id}/default")
    public Result<?> setDefaultAddress(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Set default address {} for user: {}", id, userId);
        addressService.setDefault(id, userId);
        return Result.ok();
    }

    /**
     * List user's favorites.
     */
    @GetMapping("/favorites")
    public Result<List<FavoriteVO>> favorites() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get favorites for user: {}", userId);
        List<FavoriteVO> favorites = favoriteService.listByUserId(userId);
        return Result.ok(favorites);
    }

    /**
     * Add a product to favorites.
     */
    @PostMapping("/favorites/{productId}")
    public Result<?> addFavorite(@PathVariable Long productId) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Add favorite product {} for user: {}", productId, userId);
        favoriteService.add(userId, productId);
        return Result.ok();
    }

    /**
     * Remove a product from favorites.
     */
    @DeleteMapping("/favorites/{productId}")
    public Result<?> removeFavorite(@PathVariable Long productId) {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Remove favorite product {} for user: {}", productId, userId);
        favoriteService.remove(userId, productId);
        return Result.ok();
    }

    /**
     * List user's footprints.
     */
    @GetMapping("/footprints")
    public Result<List<FootprintVO>> footprints() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Get footprints for user: {}", userId);
        List<FootprintVO> footprints = footprintService.listByUserId(userId);
        return Result.ok(footprints);
    }

    /**
     * Clear all footprints.
     */
    @DeleteMapping("/footprints")
    public Result<?> clearFootprints() {
        long userId = StpUtil.getLoginIdAsLong();
        log.info("Clear all footprints for user: {}", userId);
        footprintService.clearAll(userId);
        return Result.ok();
    }
}
