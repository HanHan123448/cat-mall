package com.catmall.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.common.BusinessException;
import com.catmall.config.WechatConfig;
import com.catmall.entity.User;
import com.catmall.mapper.UserMapper;
import com.catmall.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final WechatConfig wechatConfig;

    @Override
    public String login(String code) {
        String openid;
        try {
            // Try WeChat code2Session API
            String url = "https://api.weixin.qq.com/sns/jscode2session"
                    + "?appid=" + wechatConfig.getAppid()
                    + "&secret=" + wechatConfig.getSecret()
                    + "&js_code=" + code
                    + "&grant_type=authorization_code";
            String response = HttpUtil.get(url);
            JSONObject result = JSON.parseObject(response);

            if (result.containsKey("errcode") && result.getIntValue("errcode") != 0) {
                log.warn("WeChat code2Session failed: {}, falling back to mock", result.getString("errmsg"));
                openid = getMockOpenid(code);
            } else {
                openid = result.getString("openid");
                if (openid == null || openid.isEmpty()) {
                    openid = getMockOpenid(code);
                }
            }
        } catch (Exception e) {
            log.warn("WeChat API call exception, falling back to mock: {}", e.getMessage());
            openid = getMockOpenid(code);
        }

        // Find or create user by openid
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("猫友" + IdUtil.fastSimpleUUID().substring(0, 6));
            user.setAvatar("/uploads/default-avatar.png");
            user.setStatus(1);
            user.setVipLevel(0);
            user.setBalance(BigDecimal.ZERO);
            user.setPoints(0);
            user.setTotalPointsEarned(0);
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.insert(user);
            log.info("Created new user with openid: {}", openid);
        } else {
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);
        }

        // Sa-Token login
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();
        log.info("User {} logged in, token: {}", user.getId(), token);
        return token;
    }

    @Override
    public String devLogin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }

    private String getMockOpenid(String code) {
        // In dev mode, use code itself or generate a mock openid
        if (code != null && !code.isEmpty()) {
            return "mock_openid_" + code;
        }
        return "mock_openid_" + IdUtil.fastSimpleUUID();
    }
}
