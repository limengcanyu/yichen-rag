package com.yichen.rag.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

@DisplayName("业务异常")
class BizExceptionTest {

    @Test
    @DisplayName("携带错误码且消息可渲染")
    void should_carry_error_code_and_message() {
        BizException ex = new BizException(ErrorCode.INGEST_TASK_RETRY_EXCEEDED, 3);

        assertThat(ex.errorCode()).isEqualTo(ErrorCode.INGEST_TASK_RETRY_EXCEEDED);
        assertThat(ex.getMessage()).isEqualTo("重试次数已达上限（3 次）");
        assertThat(ex.errorCode().httpStatus()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("无参构造保留默认消息")
    void should_use_default_message_when_no_args() {
        BizException ex = new BizException(ErrorCode.KB_NOT_FOUND);

        assertThat(ex.getMessage()).isEqualTo("知识库不存在");
    }
}
