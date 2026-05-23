package com.aidrama.test.common.exception;

import com.aidrama.common.exception.BusinessException;
import com.aidrama.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionTest {

    @Test
    void shouldConstructFromErrorCode() {
        BusinessException ex = new BusinessException(ErrorCode.PARAM_INVALID);

        assertThat(ex.getCode()).isEqualTo(1001);
        assertThat(ex.getMessage()).isEqualTo("参数校验失败");
    }

    @Test
    void shouldConstructFromErrorCodeWithCustomMessage() {
        BusinessException ex = new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "用户不存在");

        assertThat(ex.getCode()).isEqualTo(1004);
        assertThat(ex.getMessage()).isEqualTo("用户不存在");
    }

    @Test
    void shouldConstructFromCodeAndMessage() {
        BusinessException ex = new BusinessException(9999, "自定义错误");

        assertThat(ex.getCode()).isEqualTo(9999);
        assertThat(ex.getMessage()).isEqualTo("自定义错误");
    }

    @Test
    void shouldBeRuntimeException() {
        BusinessException ex = new BusinessException(ErrorCode.SUCCESS);
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    void codeAndMessageShouldBeIndependentPerInstance() {
        BusinessException ex1 = new BusinessException(1001, "错误A");
        BusinessException ex2 = new BusinessException(2001, "错误B");

        assertThat(ex1.getCode()).isEqualTo(1001);
        assertThat(ex1.getMessage()).isEqualTo("错误A");
        assertThat(ex2.getCode()).isEqualTo(2001);
        assertThat(ex2.getMessage()).isEqualTo("错误B");
    }
}
