package com.carsales.service.impl;

import com.carsales.entity.User;
import com.carsales.mapper.UserMapper;
import com.carsales.service.UserService;
import com.carsales.util.TokenUtil;
import com.carsales.vo.LoginRequest;
import com.carsales.vo.LoginResponse;
import com.carsales.vo.RegisterRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    /** Token 有效期（秒）：7天 */
    private static final long TOKEN_TTL = 7 * 24 * 3600L;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public LoginResponse login(LoginRequest req) {
        if (req.getUsername() == null || req.getPassword() == null) {
            throw new RuntimeException("用户名和密码不能为空");
        }
        User user = userMapper.findByUsername(req.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        String encPwd = md5(req.getPassword());
        if (!encPwd.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 生成新 token，踢掉旧 token
        String oldToken = (String) redisTemplate.opsForValue().get(TokenUtil.userTokenKey(user.getId()));
        if (oldToken != null) {
            redisTemplate.delete(TokenUtil.tokenKey(oldToken));
        }

        String token = TokenUtil.generateToken();
        redisTemplate.opsForValue().set(TokenUtil.tokenKey(token), user.getId(), TOKEN_TTL, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(TokenUtil.userTokenKey(user.getId()), token, TOKEN_TTL, TimeUnit.SECONDS);

        return new LoginResponse(token, user.getUsername(), user.getRealName(), user.getId());
    }

    @Override
    public void register(RegisterRequest req) {
        if (req.getUsername() == null || req.getPassword() == null) {
            throw new RuntimeException("用户名和密码不能为空");
        }
        if (req.getUsername().length() < 3 || req.getUsername().length() > 20) {
            throw new RuntimeException("用户名长度需在 3-20 位");
        }
        if (req.getPassword().length() < 6) {
            throw new RuntimeException("密码长度不能少于 6 位");
        }
        User existing = userMapper.findByUsername(req.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已被注册");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(md5(req.getPassword()));
        user.setRealName(req.getRealName());
        user.setPhone(req.getPhone());
        user.setEmail(req.getEmail());
        user.setRole("user");
        userMapper.insert(user);
        log.info("新用户注册：{}", req.getUsername());
    }

    @Override
    public Integer getUserIdByToken(String token) {
        if (token == null) return null;
        Object val = redisTemplate.opsForValue().get(TokenUtil.tokenKey(token));
        if (val == null) return null;
        return (val instanceof Integer) ? (Integer) val : Integer.valueOf(val.toString());
    }

    @Override
    public void logout(String token) {
        if (token == null) return;
        Integer userId = getUserIdByToken(token);
        redisTemplate.delete(TokenUtil.tokenKey(token));
        if (userId != null) {
            redisTemplate.delete(TokenUtil.userTokenKey(userId));
        }
    }

    private String md5(String input) {
        return DigestUtils.md5DigestAsHex(input.getBytes(StandardCharsets.UTF_8));
    }
}
