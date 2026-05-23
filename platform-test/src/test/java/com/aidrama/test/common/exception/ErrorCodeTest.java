package com.aidrama.test.common.exception;

import com.aidrama.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorCodeTest {

    @Test
    void successShouldHaveZeroCode() {
        assertThat(ErrorCode.SUCCESS.getCode()).isZero();
        assertThat(ErrorCode.SUCCESS.getMessage()).isEqualTo("success");
    }

    @Test
    void notImplementedShouldHave501() {
        assertThat(ErrorCode.NOT_IMPLEMENTED.getCode()).isEqualTo(501);
        assertThat(ErrorCode.NOT_IMPLEMENTED.getMessage()).isEqualTo("功能尚未开放");
    }

    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void everyCodeShouldHaveNonBlankMessage(ErrorCode errorCode) {
        assertThat(errorCode.getMessage())
                .isNotBlank()
                .as("ErrorCode.%s should have a non-blank message", errorCode.name());
    }

    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void codeShouldBeDistinct(ErrorCode errorCode) {
        long count = java.util.Arrays.stream(ErrorCode.values())
                .filter(e -> e.getCode() == errorCode.getCode())
                .count();
        assertThat(count).isOne();
    }

    @Test
    void paramInvalidShouldBe1001() {
        assertThat(ErrorCode.PARAM_INVALID.getCode()).isEqualTo(1001);
        assertThat(ErrorCode.PARAM_INVALID.getMessage()).isEqualTo("参数校验失败");
    }

    @Test
    void systemErrorShouldBe9999() {
        assertThat(ErrorCode.SYSTEM_ERROR.getCode()).isEqualTo(9999);
        assertThat(ErrorCode.SYSTEM_ERROR.getMessage()).isEqualTo("系统错误,请联系管理员");
    }
}
