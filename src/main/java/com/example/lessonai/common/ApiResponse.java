package com.example.lessonai.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一响应")
/**
 * 后端统一响应结构。
 *
 * <p>所有普通 JSON 接口都使用该结构返回，便于前端统一处理成功、失败和提示信息。
 * 文件预览接口返回的是二进制资源流，不使用该包装结构。</p>
 */
public class ApiResponse<T> {

    @Schema(description = "是否成功")
    private boolean success;

    @Schema(description = "响应码")
    private Integer code;

    @Schema(description = "响应消息")
    private String message;

    @Schema(description = "响应数据")
    private T data;

    /**
     * 返回成功响应，默认消息为 success。
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, 200, "success", data);
    }

    /**
     * 返回成功响应，并允许业务层自定义提示消息。
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, 200, message, data);
    }

    /**
     * 返回失败响应。
     *
     * @param code 业务错误码或 HTTP 语义错误码
     * @param message 给前端展示的友好错误信息
     */
    public static <T> ApiResponse<T> fail(Integer code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }
}
