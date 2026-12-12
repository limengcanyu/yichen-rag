package com.yichen.rag.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.yichen.rag.common.api.TraceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@DisplayName("链路 ID 过滤器")
class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    @DisplayName("透传客户端传入的 X-Request-Id")
    void should_pass_through_client_trace_id() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        request.addHeader(TraceContext.HEADER, "client-trace-1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getHeader(TraceContext.HEADER)).isEqualTo("client-trace-1");
        assertThat(MDC.get(TraceContext.MDC_KEY)).isNull();
    }

    @Test
    @DisplayName("缺失时生成 32 位十六进制链路 ID")
    void should_generate_trace_id_when_absent() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getHeader(TraceContext.HEADER)).matches("[0-9a-f]{32}");
    }

    @Test
    @DisplayName("空白请求头视为缺失")
    void should_generate_trace_id_when_header_blank() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        request.addHeader(TraceContext.HEADER, "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getHeader(TraceContext.HEADER)).matches("[0-9a-f]{32}");
    }
}
