package com.yichen.rag.common.api;

import org.slf4j.MDC;

/** 链路 ID 上下文。所有响应与日志都从这里取 traceId，不重复生成。 */
public final class TraceContext {

    public static final String MDC_KEY = "traceId";
    public static final String HEADER = "X-Request-Id";

    private TraceContext() {}

    public static String traceId() {
        String value = MDC.get(MDC_KEY);
        return value == null ? "" : value;
    }
}
