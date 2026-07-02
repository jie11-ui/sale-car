package com.carsales.controller;

import com.carsales.service.UserService;
import com.carsales.vo.LoginRequest;
import com.carsales.vo.LoginResponse;
import com.carsales.vo.RegisterRequest;
import com.carsales.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户接口
 *
 * POST /api/user/register   注册
 * POST /api/user/login      登录
 * POST /api/user/logout     退出登录
 * GET  /api/user/info       获取当前用户信息（需要 token）
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterRequest req) {
        try {
            userService.register(req);
            return Result.success("注册成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest req) {
        try {
            LoginResponse resp = userService.login(req);
            return Result.success(resp);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<?> logout(@RequestHeader(value = "Authorization", required = false) String auth) {
        String token = extractToken(auth);
        userService.logout(token);
        return Result.success("已退出登录");
    }

    @GetMapping("/info")
    public Result<?> info(@RequestHeader(value = "Authorization", required = false) String auth) {
        String token = extractToken(auth);
        Integer userId = userService.getUserIdByToken(token);
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        return Result.success(userId);
    }

    /** 从 "Bearer xxx" 中提取 token */
    private String extractToken(String auth) {
        if (auth == null) return null;
        if (auth.startsWith("Bearer ")) return auth.substring(7);
        return auth;
    }
}
