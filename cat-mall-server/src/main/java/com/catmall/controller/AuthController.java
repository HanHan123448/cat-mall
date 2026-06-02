package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.catmall.common.Result;
import com.catmall.dto.DevLoginDTO;
import com.catmall.dto.LoginDTO;
import com.catmall.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Value("${app.mock-mode:false}")
    private boolean mockMode;

    /**
     * MiniProgram login: exchange code for token.
     */
    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody LoginDTO loginDTO) {
        log.info("User login with code: {}", loginDTO.getCode());
        String token = authService.login(loginDTO.getCode());
        return Result.ok(Collections.singletonMap("token", token));
    }

    /**
     * Dev-only login: directly login with userId (only in mock/dev mode).
     */
    @PostMapping("/dev-login")
    public Result<Map<String, String>> devLogin(@RequestBody DevLoginDTO devLoginDTO) {
        if (!mockMode) {
            return Result.fail("Dev login is only available in mock mode");
        }
        log.info("Dev login with userId: {}", devLoginDTO.getUserId());
        String token = authService.devLogin(devLoginDTO.getUserId());
        return Result.ok(Collections.singletonMap("token", token));
    }
}
