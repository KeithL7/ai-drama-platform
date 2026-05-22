package com.aidrama.common.exception;

import lombok.Getter;

/**
 * 业务异常.
 *
 * <p>由 Service 层抛出,GlobalExceptionHandler 统一捕获并包装成 ApiResponse 返回.
 * Controller 不要 try-catch 此异常.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.code = errorCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
