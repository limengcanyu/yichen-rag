package com.yichen.rag.common.api;

import java.text.MessageFormat;
import org.springframework.http.HttpStatus;

/**
 * 业务错误码。
 *
 * <p>码段划分：1xxxx 通用/参数，2xxxx 认证与权限，3xxxx 知识库与文档，4xxxx 入库任务，5xxxx 检索与问答，6xxxx 模型服务，7xxxx 配额与限流，9xxxx
 * 系统。
 *
 * <p>新增错误码必须同步 docs/04-接口契约.md 与单测中的段位校验；错误码只增不重用。
 */
public enum ErrorCode {
    PARAM_INVALID(10001, "参数校验失败", HttpStatus.BAD_REQUEST),
    METHOD_NOT_ALLOWED(10002, "请求方法不支持", HttpStatus.METHOD_NOT_ALLOWED),
    RESOURCE_NOT_FOUND(10003, "资源不存在", HttpStatus.NOT_FOUND),

    UNAUTHORIZED(20001, "未登录或令牌已失效", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(20003, "无权限访问", HttpStatus.FORBIDDEN),

    KB_NOT_FOUND(30001, "知识库不存在", HttpStatus.NOT_FOUND),
    DOCUMENT_DUPLICATED(30002, "文档已存在且内容未变更", HttpStatus.CONFLICT),

    UNSUPPORTED_FILE_TYPE(40001, "不支持的文件类型", HttpStatus.BAD_REQUEST),
    DOCUMENT_PARSE_FAILED(40003, "文档解析失败", HttpStatus.UNPROCESSABLE_CONTENT),
    INGEST_TASK_RETRY_EXCEEDED(40004, "重试次数已达上限（{0} 次）", HttpStatus.CONFLICT),

    KB_HAS_NO_VECTOR(50001, "知识库暂无可用向量", HttpStatus.CONFLICT),
    RETRIEVAL_EMPTY(50002, "未检索到相关内容", HttpStatus.OK),

    MODEL_NOT_CONFIGURED(60001, "模型未配置", HttpStatus.SERVICE_UNAVAILABLE),
    MODEL_TIMEOUT(60002, "模型服务超时，请重试", HttpStatus.GATEWAY_TIMEOUT),
    MODEL_RATE_LIMITED(60003, "模型服务限流", HttpStatus.TOO_MANY_REQUESTS),

    QUOTA_EXCEEDED(70001, "提问次数超出配额", HttpStatus.TOO_MANY_REQUESTS),

    INTERNAL_ERROR(90001, "系统内部错误", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }

    /** 用 {@link MessageFormat} 渲染带参消息；无参时原样返回，避免单引号被吞。 */
    public String format(Object... args) {
        if (args == null || args.length == 0) {
            return message;
        }
        return MessageFormat.format(message, args);
    }
}
