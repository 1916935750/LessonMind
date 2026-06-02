package com.example.lessonai.exception;

import com.example.lessonai.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@Slf4j
@RestControllerAdvice
/**
 * 全局异常处理器。
 *
 * <p>集中处理 Controller 层抛出的异常，避免每个接口重复写 try-catch。
 * 对前端返回友好的错误消息，同时对系统异常打印日志。</p>
 */
public class GlobalExceptionHandler {

    /**
     * 处理业务异常，例如文件不存在、文件类型不支持、重复解析等。
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        return ResponseEntity.status(resolveHttpStatus(ex.getCode()))
                .body(ApiResponse.fail(ex.getCode(), ex.getMessage()));
    }

    /**
     * 处理超过 Spring Multipart 限制的文件上传异常。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex) {
        return ApiResponse.fail(400, "文件大小不能超过50MB");
    }

    /**
     * 处理 multipart 请求格式错误或 Content-Type 不正确的情况。
     */
    @ExceptionHandler({MultipartException.class, HttpMediaTypeNotSupportedException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMultipartException(Exception ex) {
        return ApiResponse.fail(400, "文件上传请求格式不正确");
    }

    /**
     * 处理参数校验异常。
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidationException(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException validException
                && validException.getBindingResult().getFieldError() != null) {
            return ApiResponse.fail(400, validException.getBindingResult().getFieldError().getDefaultMessage());
        }
        if (ex instanceof MissingServletRequestParameterException missingException) {
            return ApiResponse.fail(400, "缺少必填参数：" + missingException.getParameterName());
        }
        return ApiResponse.fail(400, "请求参数不合法");
    }

    /**
     * 兜底异常处理。
     *
     * <p>真实项目中可以结合日志系统、链路追踪或告警平台进一步处理。</p>
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception ex) {
        log.error("系统异常", ex);
        return ApiResponse.fail(500, "系统异常，请稍后重试");
    }

    /**
     * 将业务错误码映射为更准确的 HTTP 状态。
     */
    private HttpStatus resolveHttpStatus(Integer code) {
        if (code == null) {
            return HttpStatus.BAD_REQUEST;
        }
        return switch (code) {
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 403 -> HttpStatus.FORBIDDEN;
            case 404 -> HttpStatus.NOT_FOUND;
            case 500 -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
