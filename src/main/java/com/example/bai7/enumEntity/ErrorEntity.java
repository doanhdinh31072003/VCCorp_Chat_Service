package com.example.bai7.enumEntity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ErrorEntity {
    CREATE_REFRESH_ERROR(401, "cant create refresh token"),
    USER_EXISTED(404, "User has existed"),
    USER_NOT_FOUND(404, "User has not found"),
    PASSWORD_INVALID(404, "invalid password"),
    GENERATETOKEN_ERROR(401, "generate token has a error"),
    TOKEN_IN_BLACKLIST(401, "token in black list"),
    TOKEN_INVALID(401, "token invalid"),
    EXCESS_TIME(401,"over allowed limit");
    private final int code;
    private final String message;
}