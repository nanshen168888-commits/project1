package com.platform.common.api;

import lombok.Getter;

@Getter
public enum ResultStatus {

    SUCCESS(200, "Success"),

    FAILED(500, "Server Error"),

    BAD_REQUEST(400, "Bad Request"),

    UNAUTHORIZED(401, "Unauthorized"),

    FORBIDDEN(403, "Forbidden"),

    NOT_FOUND(404, "Not Found"),

    USER_NOT_FOUND(10001, "User does not exist"),

    PASSWORD_ERROR(10002, "Incorrect password"),

    EMAIL_ALREADY_EXISTS(10003, "Email already exists"),

    EMAIL_NOT_VERIFIED(10004, "Email not verified"),

    ACCOUNT_DISABLED(10005, "Account disabled"),

    ACCOUNT_FROZEN(10006, "Account frozen");

    private final Integer code;

    private final String message;

    ResultStatus(Integer code,
                 String message) {

        this.code = code;
        this.message = message;
    }

}