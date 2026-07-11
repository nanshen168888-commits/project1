package com.platform.common.utils;

import java.util.UUID;

/**
 * TraceId 工具类
 */
public final class TraceIdUtils {

    private TraceIdUtils() {
    }

    /**
     * 生成 TraceId
     */
    public static String generate() {

        return UUID.randomUUID().toString();

    }

}