package com.platform.common.validation;

/**
 * 校验分组
 */
public interface ValidationGroups {

    /**
     * 创建操作
     */
    interface Create {}

    /**
     * 更新操作
     */
    interface Update {}

    /**
     * 查询操作
     */
    interface Query {}

    /**
     * 删除操作
     */
    interface Delete {}
}