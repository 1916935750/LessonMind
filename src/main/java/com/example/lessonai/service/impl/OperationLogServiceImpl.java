package com.example.lessonai.service.impl;

import com.example.lessonai.common.AuthContext;
import com.example.lessonai.common.AuthUser;
import com.example.lessonai.entity.OperationLog;
import com.example.lessonai.mapper.OperationLogMapper;
import com.example.lessonai.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 操作日志服务实现。
 *
 * <p>记录关键用户行为。日志记录失败不应影响主业务，因此调用方可以按需捕获异常；
 * 当前实现直接写入数据库，适合课程项目和本地演示。</p>
 */
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public void record(String action, Long targetId, String detail, HttpServletRequest request) {
        AuthUser user = AuthContext.get();
        record(user == null ? null : user.getUserId(),
                user == null ? null : user.getUsername(),
                action, targetId, detail, request);
    }

    @Override
    public void record(Long userId, String username, String action, Long targetId, String detail, HttpServletRequest request) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setAction(action);
        log.setTargetId(targetId);
        log.setDetail(truncate(detail, 500));
        log.setIp(resolveIp(request));
        log.setUserAgent(truncate(request == null ? null : request.getHeader("User-Agent"), 500));
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }

    private String resolveIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String truncate(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
