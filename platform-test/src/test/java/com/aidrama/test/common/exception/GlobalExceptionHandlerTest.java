package com.aidrama.test.common.exception;

import com.aidrama.common.exception.BusinessException;
import com.aidrama.common.exception.ErrorCode;
import com.aidrama.common.exception.GlobalExceptionHandler;
import com.aidrama.common.result.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleBusinessException() {
        BusinessException ex = new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);

        ApiResponse<Void> resp = handler.handleBusinessException(ex);

        assertThat(resp.getCode()).isEqualTo(1004);
        assertThat(resp.getMessage()).isEqualTo("资源不存在");
        assertThat(resp.getData()).isNull();
    }

    @Test
    void shouldHandleBusinessExceptionWithCustomMessage() {
        BusinessException ex = new BusinessException(1001, "自定义信息");

        ApiResponse<Void> resp = handler.handleBusinessException(ex);

        assertThat(resp.getCode()).isEqualTo(1001);
        assertThat(resp.getMessage()).isEqualTo("自定义信息");
    }

    @Test
    void shouldHandleValidationException() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "dto");
        bindingResult.addError(new FieldError("dto", "name", "名称不能为空"));
        bindingResult.addError(new FieldError("dto", "age", "年龄必须大于0"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ApiResponse<Void> resp = handler.handleValidException(ex);

        assertThat(resp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
        assertThat(resp.getMessage()).contains("名称不能为空");
        assertThat(resp.getMessage()).contains("年龄必须大于0");
        assertThat(resp.getData()).isNull();
    }

    @Test
    void shouldHandleValidationExceptionSingleField() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "dto");
        bindingResult.addError(new FieldError("dto", "email", "邮箱格式不正确"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ApiResponse<Void> resp = handler.handleValidException(ex);

        assertThat(resp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
        assertThat(resp.getMessage()).isEqualTo("邮箱格式不正确");
    }

    @Test
    void shouldHandleGenericException() {
        Exception ex = new RuntimeException("未知运行时异常");

        ApiResponse<Void> resp = handler.handleException(ex);

        assertThat(resp.getCode()).isEqualTo(ErrorCode.SYSTEM_ERROR.getCode());
        assertThat(resp.getMessage()).isEqualTo("系统错误,请联系管理员");
        assertThat(resp.getData()).isNull();
    }
}
