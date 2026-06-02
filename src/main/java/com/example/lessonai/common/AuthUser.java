package com.example.lessonai.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登录用户信息。
 *
 * <p>JWT 解析成功后会把用户信息放入 AuthContext，业务代码可直接读取当前用户。</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthUser {

    /**
     * 用户 ID。
     */
    private Long userId;

    /**
     * 登录账号。
     */
    private String username;

    /**
     * 用户昵称。
     */
    private String nickname;
}
