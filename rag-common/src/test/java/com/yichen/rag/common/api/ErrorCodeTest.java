package com.yichen.rag.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("错误码")
class ErrorCodeTest {

    @Test
    @DisplayName("错误码不重复")
    void should_have_unique_codes() {
        long distinct = Arrays.stream(ErrorCode.values()).map(ErrorCode::code).distinct().count();

        assertThat(distinct).isEqualTo(ErrorCode.values().length);
    }

    @Test
    @DisplayName("错误码为五位且段位与域对应")
    void should_follow_segment_rule() {
        for (ErrorCode errorCode : ErrorCode.values()) {
            int code = errorCode.code();
            assertThat(String.valueOf(code)).hasSize(5);
            assertThat(errorCode.httpStatus()).isNotNull();
            assertThat(errorCode.message()).isNotBlank();
        }
    }

    @Test
    @DisplayName("通用错误码在 1xxxx 段")
    void should_place_common_codes_in_first_segment() {
        assertThat(ErrorCode.PARAM_INVALID.code()).isBetween(10000, 19999);
        assertThat(ErrorCode.UNAUTHORIZED.code()).isBetween(20000, 29999);
        assertThat(ErrorCode.KB_NOT_FOUND.code()).isBetween(30000, 39999);
        assertThat(ErrorCode.UNSUPPORTED_FILE_TYPE.code()).isBetween(40000, 49999);
        assertThat(ErrorCode.KB_HAS_NO_VECTOR.code()).isBetween(50000, 59999);
        assertThat(ErrorCode.MODEL_TIMEOUT.code()).isBetween(60000, 69999);
        assertThat(ErrorCode.INTERNAL_ERROR.code()).isBetween(90000, 99999);
    }

    @Test
    @DisplayName("带参消息按 MessageFormat 渲染")
    void should_render_message_with_args() {
        assertThat(ErrorCode.INGEST_TASK_RETRY_EXCEEDED.format(3)).isEqualTo("重试次数已达上限（3 次）");
    }

    @Test
    @DisplayName("无参时原样返回消息")
    void should_return_raw_message_when_no_args() {
        assertThat(ErrorCode.PARAM_INVALID.format()).isEqualTo("参数校验失败");
    }
}
