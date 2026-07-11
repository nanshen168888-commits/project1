package com.platform.common.exception;

import com.platform.common.api.Result;
import com.platform.common.api.ResultStatus;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {

        log.warn("Business Exception：{}", e.getMessage());

        return Result.failure(
                e.getCode(),
                e.getMessage()
        );
    }

    /**
     * @Valid 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {

        String message = e.getBindingResult()
                .getFieldError()
                .getDefaultMessage();

        return Result.failure(
                ResultStatus.BAD_REQUEST.getCode(),
                message
        );
    }

    /**
     * GET 参数校验异常
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {

        String message = e.getBindingResult()
                .getFieldError()
                .getDefaultMessage();

        return Result.failure(
                ResultStatus.BAD_REQUEST.getCode(),
                message
        );
    }

    /**
     * 单个参数校验异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {

        return Result.failure(
                ResultStatus.BAD_REQUEST.getCode(),
                e.getMessage()
        );
    }

    /**
     * 未知异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {

        log.error("System Exception", e);

        return Result.failure(
                ResultStatus.FAILED.getCode(),
                "Internal Server Error"
        );
    }

}