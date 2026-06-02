package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 登录成功返回对象。
 */
@Data
@Builder
@Schema(description = "登录响应")
public class LoginVO {

    @Schema(description = "JWT Token")
    private String token;

    @Schema(description = "Token类型")
    private String tokenType;

    @Schema(description = "过期时间，毫秒时间戳")
    private Long expiresAt;

    @Schema(description = "当前用户")
    private AuthUserVO user;
}
