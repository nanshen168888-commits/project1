package com.platform.common.exception;

import com.platform.common.api.ResultStatus;
import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 构造方法（使用状态码）
     */
    public BusinessException(ResultStatus status) {
        super(status.getMessage());
        this.code = status.getCode();
    }

    /**
     * 构造方法（自定义消息）
     */
    public BusinessException(ResultStatus status, String message) {
        super(message);
        this.code = status.getCode();
    }

    /**
     * 构造方法（自定义错误码）
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

}