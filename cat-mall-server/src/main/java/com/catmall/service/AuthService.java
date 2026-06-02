package com.catmall.service;

public interface AuthService {

    /**
     * MiniProgram login: exchange code for token.
     * In dev/mock mode, create/find user by mock openid.
     * In production, call WeChat code2Session API.
     *
     * @param code WeChat MiniProgram login code
     * @return Sa-Token login token
     */
    String login(String code);

    /**
     * Dev-only login: directly login with userId.
     *
     * @param userId user id
     * @return Sa-Token login token
     */
    String devLogin(Long userId);
}
