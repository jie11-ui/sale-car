package com.carsales.controller;

import com.carsales.entity.Favorite;
import com.carsales.service.FavoriteService;
import com.carsales.service.UserService;
import com.carsales.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 收藏接口
 *
 * POST /api/favorites/toggle    收藏/取消收藏（需登录）
 * GET  /api/favorites/check     检查是否已收藏（需登录）
 * GET  /api/favorites/my        获取我的收藏列表（需登录）
 */
@Slf4j
@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private UserService userService;

    /** 收藏/取消收藏 */
    @PostMapping("/toggle")
    public Result<?> toggle(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody Map<String, Integer> body) {

        Integer userId = getUserId(auth);
        if (userId == null) return Result.error(401, "请先登录");

        Integer vehicleId = body.get("vehicleId");
        if (vehicleId == null) return Result.error("vehicleId 不能为空");

        boolean favorited = favoriteService.toggle(userId, vehicleId);
//        return Result.success(Map.of("favorited", favorited));java8没有of方法
        return Result.success(Collections.singletonMap("favorited", favorited));
    }

    /** 检查当前车型是否已收藏 */
    @GetMapping("/check")
    public Result<?> check(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam Integer vehicleId) {

        Integer userId = getUserId(auth);
//        if (userId == null) return Result.success(Map.of("favorited", false));
//
//        boolean favorited = favoriteService.isFavorited(userId, vehicleId);
//        return Result.success(Map.of("favorited", favorited));
//    }
        // 如果未登录，直接返回 false
        if (userId == null) {
            return Result.success(Collections.singletonMap("favorited", false));
        }

        // 查询数据库状态
        boolean favorited = favoriteService.isFavorited(userId, vehicleId);
        return Result.success(Collections.singletonMap("favorited", favorited));
    }

    /** 获取我的收藏列表 */
    @GetMapping("/my")
    public Result<List<Favorite>> myFavorites(
            @RequestHeader(value = "Authorization", required = false) String auth) {

        Integer userId = getUserId(auth);
        if (userId == null) return Result.error(401, "请先登录");

        List<Favorite> list = favoriteService.getMyFavorites(userId);
        return Result.success(list);
    }

    private Integer getUserId(String auth) {
        if (auth == null) return null;
        String token = auth.startsWith("Bearer ") ? auth.substring(7) : auth;
        return userService.getUserIdByToken(token);
    }
}
