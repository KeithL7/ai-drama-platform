package com.aidrama.test.common.result;

import com.aidrama.common.exception.ErrorCode;
import com.aidrama.common.result.ApiResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void successShouldSetCodeToZero() {
        ApiResponse<String> resp = ApiResponse.success("hello");

        assertThat(resp.getCode()).isZero();
        assertThat(resp.getMessage()).isEqualTo("success");
        assertThat(resp.getData()).isEqualTo("hello");
        assertThat(resp.getTimestamp()).isPositive();
    }

    @Test
    void successWithNullData() {
        ApiResponse<Void> resp = ApiResponse.success();

        assertThat(resp.getCode()).isZero();
        assertThat(resp.getData()).isNull();
    }

    @Test
    void errorWithCodeAndMessage() {
        ApiResponse<Void> resp = ApiResponse.error(1001, "参数错误");

        assertThat(resp.getCode()).isEqualTo(1001);
        assertThat(resp.getMessage()).isEqualTo("参数错误");
        assertThat(resp.getData()).isNull();
        assertThat(resp.getTimestamp()).isPositive();
    }

    @Test
    void errorWithErrorCode() {
        ApiResponse<Void> resp = ApiResponse.error(ErrorCode.UNAUTHORIZED);

        assertThat(resp.getCode()).isEqualTo(1002);
        assertThat(resp.getMessage()).isEqualTo("未授权");
    }

    @Test
    void shouldBeSerializable() {
        assertThat(ApiResponse.class).isAssignableTo(java.io.Serializable.class);
    }

    @Test
    void timestampShouldBeSetOnConstruction() {
        long before = System.currentTimeMillis();
        ApiResponse<String> resp = new ApiResponse<>();
        long after = System.currentTimeMillis();

        assertThat(resp.getTimestamp()).isBetween(before, after);
    }

    @Test
    void codeShouldBeZeroForSuccessWithErrorCode() {
        // SUCCESS is an ErrorCode with code=0 and message="success"
        ApiResponse<Void> resp = ApiResponse.error(ErrorCode.SUCCESS);

        assertThat(resp.getCode()).isZero();
        assertThat(resp.getMessage()).isEqualTo("success");
    }
}
