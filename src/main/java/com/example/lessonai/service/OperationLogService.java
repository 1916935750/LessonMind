package com.example.lessonai.service;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 操作日志服务。
 */
public interface OperationLogService {

    /**
     * 记录当前登录用户的操作日志。
     */
    void record(String action, Long targetId, String detail, HttpServletRequest request);

    /**
     * 记录指定用户的操作日志，主要用于登录、注册等 AuthContext 尚未建立的场景。
     */
    void record(Long userId, String username, String action, Long targetId, String detail, HttpServletRequest request);
}
