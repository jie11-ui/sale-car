package com.carsales.util;

import java.util.UUID;

/**
 * Token 工具类
 * 使用 UUID 生成 Token，存储到 Redis 中（key=token, value=userId）
 * 无需引入额外 JWT 依赖，简洁可靠
 */
public class TokenUtil {

    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** Redis 中 token->userId 的 key 前缀 */
    public static String tokenKey(String token) {
        return "token:" + token;
    }

    /** Redis 中 userId->token 的 key 前缀（用于单点登录，踢掉旧token） */
    public static String userTokenKey(Integer userId) {
        return "user:token:" + userId;
    }
}
