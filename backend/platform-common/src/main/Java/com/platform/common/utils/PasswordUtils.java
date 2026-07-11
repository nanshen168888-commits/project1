package com.platform.common.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 */
public final class PasswordUtils {

    private static final BCryptPasswordEncoder ENCODER =
            new BCryptPasswordEncoder();

    private PasswordUtils() {
    }

    /**
     * 加密密码
     */
    public static String encode(String password) {

        return ENCODER.encode(password);

    }

    /**
     * 校验密码
     */
    public static boolean matches(String rawPassword,
                                  String encodedPassword) {

        return ENCODER.matches(
                rawPassword,
                encodedPassword
        );

    }

}