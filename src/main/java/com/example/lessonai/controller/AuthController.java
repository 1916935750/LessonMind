package com.example.lessonai.controller;

import com.example.lessonai.common.ApiResponse;
import com.example.lessonai.dto.LoginRequest;
import com.example.lessonai.dto.RegisterRequest;
import com.example.lessonai.service.AuthService;
import com.example.lessonai.vo.AuthUserVO;
import com.example.lessonai.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录注册控制器。
 */
@Tag(name = "登录注册")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录。
     */
    @Operation(summary = "登录")
    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return ApiResponse.success("登录成功", authService.login(request, servletRequest));
    }

    /**
     * 用户注册。
     */
    @Operation(summary = "注册")
    @PostMapping("/register")
    public ApiResponse<LoginVO> register(@RequestBody RegisterRequest request, HttpServletRequest servletRequest) {
        return ApiResponse.success("注册成功", authService.register(request, servletRequest));
    }

    /**
     * 查询当前登录用户。
     */
    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public ApiResponse<AuthUserVO> currentUser() {
        return ApiResponse.success(authService.currentUser());
    }
}
