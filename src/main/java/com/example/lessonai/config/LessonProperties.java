package com.example.lessonai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "lesson")
/**
 * lesson.* 业务配置映射类。
 *
 * <p>配置来源于 application.yml，例如上传目录、AI mock 开关、模型名称和 mock 延迟。
 * 使用配置类可以避免在业务代码中硬编码这些可变参数。</p>
 */
public class LessonProperties {

    /**
     * 本地文件上传目录。
     *
     * <p>可以是相对路径，例如 uploads；也可以改为绝对路径。
     * 上传时如果目录不存在，系统会自动创建。</p>
     */
    private String uploadDir = "uploads";

    /**
     * AI 解析相关配置。
     */
    private Ai ai = new Ai();

    /**
     * JWT 登录态配置。
     */
    private Jwt jwt = new Jwt();

    @Data
    /**
     * AI 解析配置。
     */
    public static class Ai {
        /**
         * 是否启用 mock 解析。
         *
         * <p>true：使用 MockAiLessonParserService；
         * false：切换到真实 AI 解析实现，目前 RealAiLessonParserService 是占位实现。</p>
         */
        private boolean mock = true;

        /**
         * 记录到解析结果表中的模型名称。
         */
        private String modelName = "mock-lesson-parser-v1";

        /**
         * mock 模式下模拟 AI 调用耗时，单位毫秒。
         *
         * <p>用于让前端能展示“正在解析中”的等待状态，更接近真实大模型调用体验。</p>
         */
        private long mockDelayMs = 3000;
    }

    @Data
    /**
     * JWT 配置。
     */
    public static class Jwt {
        /**
         * JWT 签名密钥。
         *
         * <p>生产环境必须替换为更长、更随机的密钥，并避免提交到代码仓库。</p>
         */
        private String secret = "";

        /**
         * Token 有效期，单位小时。
         */
        private long expireHours = 24;
    }
}
