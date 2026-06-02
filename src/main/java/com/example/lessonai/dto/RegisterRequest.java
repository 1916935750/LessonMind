package com.example.lessonai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 注册请求参数。
 */
@Data
@Schema(description = "注册请求")
public class RegisterRequest {

    @Schema(description = "账号，4-20位字母数字下划线")
    private String username;

    @Schema(description = "密码，8-32位，需包含多种字符")
    private String password;

    @Schema(description = "确认密码")
    private String confirmPassword;

    @Schema(description = "昵称")
    private String nickname;
}
