package com.platform.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 日期工具类
 */
public final class DateUtils {

    private DateUtils() {
    }

    /**
     * 默认日期格式
     */
    public static final String DEFAULT_PATTERN =
            "yyyy-MM-dd HH:mm:ss";

    /**
     * 当前时间
     */
    public static LocalDateTime now() {

        return LocalDateTime.now();

    }

    /**
     * 格式化时间
     */
    public static String format(LocalDateTime time) {

        if (time == null) {

            return "";

        }

        return time.format(
                DateTimeFormatter.ofPattern(DEFAULT_PATTERN));

    }

}