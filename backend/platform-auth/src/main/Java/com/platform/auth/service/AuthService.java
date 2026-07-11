package com.platform.auth.service;

import com.platform.auth.dto.LoginRequest;
import com.platform.auth.dto.LoginResponse;
import com.platform.auth.dto.RegisterRequest;
import com.platform.auth.entity.AuthInfo;

public interface AuthService {

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     */
    boolean register(RegisterRequest request);

    /**
     * 根据用户名获取认证信息
     */
    AuthInfo findByUsername(String username);

    /**
     * 更新登录信息
     */
    void updateLoginInfo(Long userId, String ip);
}