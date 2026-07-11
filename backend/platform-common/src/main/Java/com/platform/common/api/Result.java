package com.platform.common.api;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;
import com.platform.common.utils.TraceIdUtils;

/**
 * 统一API返回对象
 *
 * @param <T> 返回数据类型
 */
@Getter
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 是否成功
     */
    private final boolean success;

    /**
     * 返回消息
     */
    private final String message;

    /**
     * 返回数据
     */
    private final T data;

    /**
     * 请求追踪ID
     */
    private final String traceId;

    /**
     * 返回时间
     */
    private final LocalDateTime timestamp;

    /**
     * 私有构造方法
     */
    private Result(Integer code,
                   boolean success,
                   String message,
                   T data) {

        this.code = code;
        this.success = success;
        this.message = message;
        this.data = data;
        this.traceId = TraceIdUtils.generate();
        this.timestamp = LocalDateTime.now();
    }

    /**
     * 成功（无数据）
     */
    public static <T> Result<T> success() {

        return new Result<>(
                ResultStatus.SUCCESS.getCode(),
                true,
                ResultStatus.SUCCESS.getMessage(),
                null
        );
    }

    /**
     * 成功（有数据）
     */
    public static <T> Result<T> success(T data) {

        return new Result<>(
                ResultStatus.SUCCESS.getCode(),
                true,
                ResultStatus.SUCCESS.getMessage(),
                data
        );
    }

    /**
     * 失败（ResultStatus）
     */
    public static <T> Result<T> failure(ResultStatus status) {

        return new Result<>(
                status.getCode(),
                false,
                status.getMessage(),
                null
        );
    }

    /**
     * 失败（ResultStatus + 数据）
     */
    public static <T> Result<T> failure(ResultStatus status, T data) {

        return new Result<>(
                status.getCode(),
                false,
                status.getMessage(),
                data
        );
    }

    /**
     * 失败（自定义错误码）
     */
    public static <T> Result<T> failure(Integer code, String message) {

        return new Result<>(
                code,
                false,
                message,
                null
        );
    }

    /**
     * 失败（自定义错误码 + 数据）
     */
    public static <T> Result<T> failure(Integer code,
                                        String message,
                                        T data) {

        return new Result<>(
                code,
                false,
                message,
                data
        );
    }

}