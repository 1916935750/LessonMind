package com.example.lessonai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录请求参数。
 */
@Data
@Schema(description = "登录请求")
public class LoginRequest {

    @Schema(description = "账号", example = "admin")
    private String username;

    @Schema(description = "密码", example = "Admin@123456")
    private String password;
}
