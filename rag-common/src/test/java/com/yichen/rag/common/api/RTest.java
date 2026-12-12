package com.yichen.rag.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

@DisplayName("统一响应 R")
class RTest {

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    @DisplayName("成功响应携带 code=0、数据与链路 ID")
    void should_build_success_response_when_data_given() {
        MDC.put(TraceContext.MDC_KEY, "trace-123");

        R<String> result = R.ok("hello");

        assertThat(result.code()).isZero();
        assertThat(result.message()).isEqualTo("ok");
        assertThat(result.data()).isEqualTo("hello");
        assertThat(result.traceId()).isEqualTo("trace-123");
    }

    @Test
    @DisplayName("无数据成功响应 data 为空")
    void should_keep_null_data_when_no_payload() {
        R<Void> result = R.ok();

        assertThat(result.code()).isZero();
        assertThat(result.data()).isNull();
    }

    @Test
    @DisplayName("错误响应使用错误码与默认消息")
    void should_map_error_code_when_fail() {
        R<Void> result = R.fail(ErrorCode.KB_NOT_FOUND);

        assertThat(result.code()).isEqualTo(30001);
        assertThat(result.message()).isEqualTo("知识库不存在");
        assertThat(result.data()).isNull();
    }

    @Test
    @DisplayName("没有链路 ID 时返回空串而不是 null")
    void should_return_empty_trace_id_when_mdc_absent() {
        assertThat(R.ok().traceId()).isEmpty();
    }
}
