package com.platform.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.auth.dto.LoginRequest;
import com.platform.auth.dto.LoginResponse;
import com.platform.auth.dto.RegisterRequest;
import com.platform.auth.entity.AuthInfo;
import com.platform.auth.mapper.AuthInfoMapper;
import com.platform.auth.service.AuthService;
import com.platform.security.util.JwtUtil;
import com.platform.user.entity.User;
import com.platform.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthInfoMapper authInfoMapper;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;  // 注入 JwtUtil

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // 1. 查询认证信息
        LambdaQueryWrapper<AuthInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthInfo::getUsername, request.getUsername());
        AuthInfo authInfo = authInfoMapper.selectOne(wrapper);

        if (authInfo == null) {
            throw new RuntimeException("用户名不存在");
        }

        // 2. 验证密码（使用 BCrypt）
        if (!passwordEncoder.matches(request.getPassword(), authInfo.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 3. 检查是否锁定
        if (authInfo.getIsLocked() == 1) {
            throw new RuntimeException("账户已被锁定");
        }

        // 4. 查询用户信息
        User user = userService.getById(authInfo.getUserId());
        if (user == null || user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }

        // 5. 生成 JWT Token（替换 UUID）
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 6. 更新登录信息
        authInfo.setLastLoginTime(LocalDateTime.now());
        authInfo.setLoginCount(authInfo.getLoginCount() + 1);
        authInfoMapper.updateById(authInfo);

        return new LoginResponse(
                authInfo.getUserId(),
                authInfo.getUsername(),
                token,
                user.getRealName()
        );
    }

    @Override
    @Transactional
    public boolean register(RegisterRequest request) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<AuthInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthInfo::getUsername, request.getUsername());
        Long count = authInfoMapper.selectCount(wrapper);
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 2. 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword("{noop}" + request.getPassword());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        user.setStatus(1);
        userService.save(user);

        // 3. 创建认证信息（使用 BCrypt 加密）
        AuthInfo authInfo = new AuthInfo();
        authInfo.setUserId(user.getId());
        authInfo.setUsername(request.getUsername());
        authInfo.setPassword(passwordEncoder.encode(request.getPassword()));
        authInfo.setLoginCount(0);
        authInfo.setIsLocked(0);

        return authInfoMapper.insert(authInfo) > 0;
    }

    @Override
    public AuthInfo findByUsername(String username) {
        LambdaQueryWrapper<AuthInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthInfo::getUsername, username);
        return authInfoMapper.selectOne(wrapper);
    }

    @Override
    public void updateLoginInfo(Long userId, String ip) {
        LambdaQueryWrapper<AuthInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthInfo::getUserId, userId);
        AuthInfo authInfo = authInfoMapper.selectOne(wrapper);
        if (authInfo != null) {
            authInfo.setLastLoginIp(ip);
            authInfo.setLastLoginTime(LocalDateTime.now());
            authInfo.setLoginCount(authInfo.getLoginCount() + 1);
            authInfoMapper.updateById(authInfo);
        }
    }
}