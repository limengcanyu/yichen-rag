package com.yichen.rag.common.web;

import com.yichen.rag.common.api.BizException;
import com.yichen.rag.common.api.ErrorCode;
import com.yichen.rag.common.api.R;
import com.yichen.rag.common.api.TraceContext;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：把异常统一转成 {@link R} 信封。
 *
 * <p>业务异常按错误码携带的 HTTP 状态返回；未知异常统一 500 并记 error 日志，不把堆栈暴露给调用方。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public ResponseEntity<R<Void>> handleBiz(BizException ex) {
        ErrorCode errorCode = ex.errorCode();
        log.warn("business error code={} message={}", errorCode.code(), ex.getMessage());
        return ResponseEntity.status(errorCode.httpStatus())
                .body(new R<>(errorCode.code(), ex.getMessage(), null, TraceContext.traceId()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Void>> handleInvalidArgument(MethodArgumentNotValidException ex) {
        String detail =
                ex.getBindingResult().getFieldErrors().stream()
                        .map(this::renderFieldError)
                        .collect(Collectors.joining("; "));
        log.warn("parameter invalid: {}", detail);
        return ResponseEntity.status(ErrorCode.PARAM_INVALID.httpStatus())
                .body(
                        new R<>(
                                ErrorCode.PARAM_INVALID.code(),
                                detail.isEmpty() ? ErrorCode.PARAM_INVALID.message() : detail,
                                null,
                                TraceContext.traceId()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<R<Void>> handleNotFound(NoResourceFoundException ex) {
        log.debug("resource not found: {}", ex.getResourcePath());
        return build(ErrorCode.RESOURCE_NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND.message());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<R<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex) {
        log.debug("method not allowed: {}", ex.getMethod());
        return build(ErrorCode.METHOD_NOT_ALLOWED, ErrorCode.METHOD_NOT_ALLOWED.message());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Void>> handleUnknown(Exception ex) {
        log.error("unexpected error", ex);
        return build(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.message());
    }

    private ResponseEntity<R<Void>> build(ErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.httpStatus())
                .body(new R<>(errorCode.code(), message, null, TraceContext.traceId()));
    }

    private String renderFieldError(FieldError fieldError) {
        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
    }
}
