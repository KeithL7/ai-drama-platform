package com.aidrama.common.exception;

import lombok.Getter;

/**
 * 错误码枚举.
 *
 * <p>错误码段位约定(见 docs/04-API-SPEC.md):
 * <ul>
 *   <li>0           = 成功</li>
 *   <li>501         = 功能未开放(预留接口)</li>
 *   <li>1000-1999   = 通用错误(参数、权限)</li>
 *   <li>2000-2999   = 课程树相关</li>
 *   <li>3000-3999   = 内容相关</li>
 *   <li>4000-4999   = 进度相关</li>
 *   <li>5000-5999   = 作品相关</li>
 *   <li>9000-9999   = 系统错误</li>
 * </ul>
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "success"),

    NOT_IMPLEMENTED(501, "功能尚未开放"),

    PARAM_INVALID(1001, "参数校验失败"),
    UNAUTHORIZED(1002, "未授权"),
    FORBIDDEN(1003, "无权限"),
    RESOURCE_NOT_FOUND(1004, "资源不存在"),

    SYSTEM_ERROR(9999, "系统错误,请联系管理员");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
