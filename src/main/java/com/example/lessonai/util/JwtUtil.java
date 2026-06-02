package com.example.lessonai.util;

import com.example.lessonai.common.AuthUser;
import com.example.lessonai.config.LessonProperties;
import com.example.lessonai.exception.BusinessException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JWT 工具类。
 *
 * <p>使用 HMAC-SHA256 自行实现轻量级 JWT 生成和校验，避免引入额外依赖。
 * Token 中只放用户 ID、账号、昵称和过期时间，不放密码等敏感信息。</p>
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final LessonProperties lessonProperties;
    private final ObjectMapper objectMapper;

    /**
     * 生成 JWT。
     */
    public String generateToken(AuthUser user, long expiresAt) {
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("uid", user.getUserId());
        payload.put("username", user.getUsername());
        payload.put("nickname", user.getNickname());
        payload.put("exp", expiresAt);
        payload.put("iat", Instant.now().toEpochMilli());

        String headerPart = base64Url(toJsonBytes(header));
        String payloadPart = base64Url(toJsonBytes(payload));
        String signature = sign(headerPart + "." + payloadPart);
        return headerPart + "." + payloadPart + "." + signature;
    }

    /**
     * 校验 JWT 并解析登录用户。
     */
    public AuthUser parseToken(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(401, "请先登录");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BusinessException(401, "登录状态无效，请重新登录");
        }
        String expectedSignature = sign(parts[0] + "." + parts[1]);
        if (!constantTimeEquals(expectedSignature, parts[2])) {
            throw new BusinessException(401, "登录状态签名无效，请重新登录");
        }
        Map<String, Object> payload = readPayload(parts[1]);
        long exp = toLong(payload.get("exp"));
        if (exp < Instant.now().toEpochMilli()) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        return new AuthUser(
                toLong(payload.get("uid")),
                String.valueOf(payload.get("username")),
                String.valueOf(payload.get("nickname"))
        );
    }

    /**
     * 根据配置计算过期时间。
     */
    public long buildExpiresAt() {
        return Instant.now().plusSeconds(lessonProperties.getJwt().getExpireHours() * 3600).toEpochMilli();
    }

    private byte[] toJsonBytes(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsBytes(map);
        } catch (Exception ex) {
            throw new BusinessException(500, "生成登录凭证失败");
        }
    }

    private Map<String, Object> readPayload(String payloadPart) {
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(payloadPart);
            return objectMapper.readValue(bytes, MAP_TYPE);
        } catch (Exception ex) {
            throw new BusinessException(401, "登录状态解析失败，请重新登录");
        }
    }

    private String sign(String data) {
        String secret = lessonProperties.getJwt().getSecret();
        if (!StringUtils.hasText(secret)) {
            throw new BusinessException(500, "JWT secret is not configured");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new BusinessException(500, "生成登录签名失败");
        }
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    private boolean constantTimeEquals(String left, String right) {
        return MessageDigestLike.equals(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 常量时间比较，减少签名比较的时间侧信道风险。
     */
    private static final class MessageDigestLike {
        private static boolean equals(byte[] left, byte[] right) {
            if (left.length != right.length) {
                return false;
            }
            int result = 0;
            for (int i = 0; i < left.length; i++) {
                result |= left[i] ^ right[i];
            }
            return result == 0;
        }
    }
}
