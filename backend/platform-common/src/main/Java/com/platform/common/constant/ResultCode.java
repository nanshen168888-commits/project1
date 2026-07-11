package com.platform.common.constant;

/**
 * 响应状态码
 */
public interface ResultCode {

    int SUCCESS = 200;
    int BAD_REQUEST = 400;
    int UNAUTHORIZED = 401;
    int FORBIDDEN = 403;
    int NOT_FOUND = 404;
    int INTERNAL_ERROR = 500;

    String SUCCESS_MSG = "操作成功";
    String BAD_REQUEST_MSG = "参数错误";
    String UNAUTHORIZED_MSG = "未授权，请登录";
    String FORBIDDEN_MSG = "禁止访问";
    String NOT_FOUND_MSG = "资源不存在";
    String INTERNAL_ERROR_MSG = "服务器内部错误";
}