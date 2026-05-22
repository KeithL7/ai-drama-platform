package com.aidrama.common.result;

import com.aidrama.common.exception.ErrorCode;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一接口返回结构.
 *
 * <pre>
 * { "code": 0, "message": "success", "data": ..., "timestamp": ... }
 * </pre>
 *
 * @param <T> 业务数据类型
 */
@Data
public class ApiResponse<T> implements Serializable {

    private int code;
    private String message;
    private T data;
    private long timestamp = System.currentTimeMillis();

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> resp = new ApiResponse<>();
        resp.setCode(0);
        resp.setMessage("success");
        resp.setData(data);
        return resp;
    }

    public static <T> ApiResponse<T> success() {
        return success(null);
    }

    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> resp = new ApiResponse<>();
        resp.setCode(code);
        resp.setMessage(message);
        return resp;
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMessage());
    }
}
