package com.example.lessonai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.lessonai.common.AuthContext;
import com.example.lessonai.common.AuthUser;
import com.example.lessonai.dto.LoginRequest;
import com.example.lessonai.dto.RegisterRequest;
import com.example.lessonai.entity.SysUser;
import com.example.lessonai.exception.BusinessException;
import com.example.lessonai.mapper.SysUserMapper;
import com.example.lessonai.service.AuthService;
import com.example.lessonai.service.OperationLogService;
import com.example.lessonai.util.JwtUtil;
import com.example.lessonai.util.PasswordUtil;
import com.example.lessonai.vo.AuthUserVO;
import com.example.lessonai.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 登录注册服务实现。
 *
 * <p>负责账号安全校验、密码哈希、JWT 签发和登录注册日志记录。</p>
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final String ENABLED = "ENABLED";

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;
    private final OperationLogService operationLogService;

    @Override
    public LoginVO login(LoginRequest request, HttpServletRequest servletRequest) {
        validateLoginRequest(request);
        SysUser user = findByUsername(request.getUsername());
        if (user == null || !PasswordUtil.matches(request.getPassword(), user.getPasswordSalt(), user.getPasswordHash())) {
            throw new BusinessException(401, "账号或密码错误");
        }
        if (!ENABLED.equals(user.getStatus())) {
            throw new BusinessException(403, "账号已被禁用");
        }
        operationLogService.record(user.getId(), user.getUsername(), "LOGIN", user.getId(), "用户登录", servletRequest);
        return buildLoginVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterRequest request, HttpServletRequest servletRequest) {
        validateRegisterRequest(request);
        if (findByUsername(request.getUsername()) != null) {
            throw new BusinessException("账号已存在");
        }

        String salt = PasswordUtil.generateSalt();
        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUsername(request.getUsername().trim());
        user.setPasswordSalt(salt);
        user.setPasswordHash(PasswordUtil.hash(salt, request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname().trim() : request.getUsername().trim());
        user.setStatus(ENABLED);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        sysUserMapper.insert(user);

        operationLogService.record(user.getId(), user.getUsername(), "REGISTER", user.getId(), "用户注册", servletRequest);
        return buildLoginVO(user);
    }

    @Override
    public AuthUserVO currentUser() {
        AuthUser user = AuthContext.get();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return AuthUserVO.builder()
                .id(user.getUserId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .build();
    }

    private SysUser findByUsername(String username) {
        return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username.trim())
                .last("LIMIT 1"));
    }

    private LoginVO buildLoginVO(SysUser user) {
        long expiresAt = jwtUtil.buildExpiresAt();
        AuthUser authUser = new AuthUser(user.getId(), user.getUsername(), user.getNickname());
        return LoginVO.builder()
                .token(jwtUtil.generateToken(authUser, expiresAt))
                .tokenType("Bearer")
                .expiresAt(expiresAt)
                .user(AuthUserVO.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .nickname(user.getNickname())
                        .build())
                .build();
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            throw new BusinessException("账号和密码不能为空");
        }
    }

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null) {
            throw new BusinessException("注册参数不能为空");
        }
        if (!StringUtils.hasText(request.getUsername()) || !USERNAME_PATTERN.matcher(request.getUsername().trim()).matches()) {
            throw new BusinessException("账号需为4-20位字母、数字或下划线");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        validatePasswordStrength(request.getPassword());
        if (StringUtils.hasText(request.getNickname()) && request.getNickname().trim().length() > 20) {
            throw new BusinessException("昵称不能超过20个字符");
        }
    }

    private void validatePasswordStrength(String password) {
        if (password.length() < 8 || password.length() > 32) {
            throw new BusinessException("密码长度需为8-32位");
        }
        int categories = 0;
        if (password.matches(".*[a-z].*")) {
            categories++;
        }
        if (password.matches(".*[A-Z].*")) {
            categories++;
        }
        if (password.matches(".*\\d.*")) {
            categories++;
        }
        if (password.matches(".*[^A-Za-z0-9].*")) {
            categories++;
        }
        if (categories < 3) {
            throw new BusinessException("密码需至少包含大写字母、小写字母、数字、特殊字符中的三类");
        }
    }
}
