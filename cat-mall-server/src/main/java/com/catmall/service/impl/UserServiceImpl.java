package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.catmall.common.BusinessException;
import com.catmall.entity.User;
import com.catmall.mapper.UserMapper;
import com.catmall.service.UserService;
import com.catmall.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    @Override
    public UserVO getUserVO(Long id) {
        User user = getUserById(id);
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }

    @Override
    public void updateProfile(Long userId, User updateData) {
        User user = getUserById(userId);
        if (updateData.getNickname() != null && !updateData.getNickname().isEmpty()) {
            user.setNickname(updateData.getNickname());
        }
        if (updateData.getAvatar() != null && !updateData.getAvatar().isEmpty()) {
            user.setAvatar(updateData.getAvatar());
        }
        if (updateData.getPhone() != null && !updateData.getPhone().isEmpty()) {
            user.setPhone(updateData.getPhone());
        }
        if (updateData.getGender() != null) {
            user.setGender(updateData.getGender());
        }
        userMapper.updateById(user);
        log.info("User {} profile updated", userId);
    }
}
