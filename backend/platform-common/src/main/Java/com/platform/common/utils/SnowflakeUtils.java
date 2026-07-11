package com.platform.common.utils;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

/**
 * 雪花ID工具类
 */
public final class SnowflakeUtils {

    private static final Snowflake SNOWFLAKE =
            IdUtil.getSnowflake();

    private SnowflakeUtils() {
    }

    /**
     * 生成Long类型ID
     */
    public static long nextId() {

        return SNOWFLAKE.nextId();

    }

    /**
     * 生成字符串ID
     */
    public static String nextIdStr() {

        return SNOWFLAKE.nextIdStr();

    }

}