package com.carsales.service;

import com.carsales.vo.LoginRequest;
import com.carsales.vo.LoginResponse;
import com.carsales.vo.RegisterRequest;

public interface UserService {
    LoginResponse login(LoginRequest req);
    void register(RegisterRequest req);
    Integer getUserIdByToken(String token);
    void logout(String token);
}
