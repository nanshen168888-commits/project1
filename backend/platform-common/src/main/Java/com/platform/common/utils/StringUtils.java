package com.platform.common.utils;

public final class StringUtils {

    private StringUtils() {
    }

    /**
     * 判断是否为空
     */
    public static boolean isBlank(String value) {

        return value == null || value.trim().isEmpty();

    }

    /**
     * 判断是否非空
     */
    public static boolean isNotBlank(String value) {

        return !isBlank(value);

    }

}