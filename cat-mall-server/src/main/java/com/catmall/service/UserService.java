package com.catmall.service;

import com.catmall.entity.User;
import com.catmall.vo.UserVO;

public interface UserService {

    /**
     * Get user by id.
     */
    User getUserById(Long id);

    /**
     * Get user VO with balance, points, vip info.
     */
    UserVO getUserVO(Long id);

    /**
     * Update user profile (nickname, avatar, phone, gender).
     */
    void updateProfile(Long userId, User updateData);
}
