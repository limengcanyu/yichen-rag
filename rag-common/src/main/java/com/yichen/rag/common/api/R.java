package com.yichen.rag.common.api;

/**
 * 统一响应信封。
 *
 * <p>code = 0 表示成功；其余为 {@link ErrorCode} 定义的业务错误码。 traceId 与响应头 X-Request-Id 保持一致，便于用户报障时直接定位日志。
 */
public record R<T>(int code, String message, T data, String traceId) {

    public static final int SUCCESS_CODE = 0;

    public static <T> R<T> ok(T data) {
        return new R<>(SUCCESS_CODE, "ok", data, TraceContext.traceId());
    }

    public static R<Void> ok() {
        return ok(null);
    }

    public static <T> R<T> fail(ErrorCode errorCode, Object... args) {
        return new R<>(errorCode.code(), errorCode.format(args), null, TraceContext.traceId());
    }

    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null, TraceContext.traceId());
    }
}
