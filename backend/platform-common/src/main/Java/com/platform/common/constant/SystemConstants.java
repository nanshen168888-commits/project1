package com.platform.common.constant;

/**
 * 系统常量
 */
public final class SystemConstants {

    private SystemConstants() {
    }

    /**
     * Token Header
     */
    public static final String TOKEN_HEADER = "Authorization";

    /**
     * Token Prefix
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 默认分页
     */
    public static final Integer DEFAULT_PAGE = 1;

    /**
     * 默认每页数量
     */
    public static final Integer DEFAULT_PAGE_SIZE = 20;

    /**
     * 最大分页
     */
    public static final Integer MAX_PAGE_SIZE = 100;

    /**
     * 删除
     */
    public static final Integer DELETED = 1;

    /**
     * 正常
     */
    public static final Integer NOT_DELETED = 0;

    /**
     * 默认语言
     */
    public static final String DEFAULT_LANGUAGE = "en";

}