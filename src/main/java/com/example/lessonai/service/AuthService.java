package com.example.lessonai.service;

import com.example.lessonai.dto.LoginRequest;
import com.example.lessonai.dto.RegisterRequest;
import com.example.lessonai.vo.AuthUserVO;
import com.example.lessonai.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 登录注册服务。
 */
public interface AuthService {

    /**
     * 登录并返回 JWT。
     */
    LoginVO login(LoginRequest request, HttpServletRequest servletRequest);

    /**
     * 注册新用户。
     */
    LoginVO register(RegisterRequest request, HttpServletRequest servletRequest);

    /**
     * 获取当前登录用户信息。
     */
    AuthUserVO currentUser();
}
