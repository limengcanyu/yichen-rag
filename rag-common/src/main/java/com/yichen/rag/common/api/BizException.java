package com.yichen.rag.common.api;

/**
 * 业务异常。
 *
 * <p>携带 {@link ErrorCode} 与可选参数，由全局异常处理器转换为统一响应；不要在业务层拼装 R。
 */
public class BizException extends RuntimeException {

    private final transient ErrorCode errorCode;

    public BizException(ErrorCode errorCode, Object... args) {
        super(errorCode.format(args));
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
