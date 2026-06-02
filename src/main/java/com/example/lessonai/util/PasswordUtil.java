package com.example.lessonai.util;

import com.example.lessonai.exception.BusinessException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * 密码工具类。
 *
 * <p>密码采用“盐 + SHA-256 哈希”保存，不保存明文，也不做可逆解密。
 * 登录时重新计算哈希并比对。真实生产项目建议使用 BCrypt、Argon2 或 PBKDF2。</p>
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * 生成随机盐。
     */
    public static String generateSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /**
     * 使用盐对密码计算 SHA-256 哈希。
     */
    public static String hash(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new BusinessException(500, "密码加密算法不可用");
        }
    }

    /**
     * 校验明文密码是否匹配已保存的哈希。
     */
    public static boolean matches(String rawPassword, String salt, String expectedHash) {
        return hash(salt, rawPassword).equalsIgnoreCase(expectedHash);
    }
}
