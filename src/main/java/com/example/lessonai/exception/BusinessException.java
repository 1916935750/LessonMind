package com.example.lessonai.exception;

import lombok.Getter;

@Getter
/**
 * 业务异常。
 *
 * <p>用于表达参数错误、文件不存在、状态不允许解析等业务问题。
 * GlobalExceptionHandler 会捕获该异常并转换为统一响应。</p>
 */
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
