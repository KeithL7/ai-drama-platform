package com.aidrama.test.common.result;

import com.aidrama.common.result.PageResponse;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseTest {

    @Test
    void ofShouldSetAllFields() {
        List<String> records = List.of("a", "b", "c");

        PageResponse<String> resp = PageResponse.of(records, 100, 1, 10);

        assertThat(resp.getRecords()).containsExactly("a", "b", "c");
        assertThat(resp.getTotal()).isEqualTo(100);
        assertThat(resp.getPage()).isEqualTo(1);
        assertThat(resp.getSize()).isEqualTo(10);
    }

    @Test
    void shouldHandleEmptyRecords() {
        PageResponse<String> resp = PageResponse.of(Collections.emptyList(), 0, 1, 10);

        assertThat(resp.getRecords()).isEmpty();
        assertThat(resp.getTotal()).isZero();
    }

    @Test
    void shouldHandleZeroPage() {
        PageResponse<String> resp = PageResponse.of(List.of(), 0, 0, 0);

        assertThat(resp.getPage()).isZero();
        assertThat(resp.getSize()).isZero();
    }

    @Test
    void shouldHandleLargeValues() {
        List<Long> records = List.of(1L);
        long total = Long.MAX_VALUE;

        PageResponse<Long> resp = PageResponse.of(records, total, 9999, 200);

        assertThat(resp.getTotal()).isEqualTo(Long.MAX_VALUE);
        assertThat(resp.getPage()).isEqualTo(9999);
        assertThat(resp.getSize()).isEqualTo(200);
    }

    @Test
    void shouldBeSerializable() {
        assertThat(PageResponse.class).isAssignableTo(java.io.Serializable.class);
    }
}
