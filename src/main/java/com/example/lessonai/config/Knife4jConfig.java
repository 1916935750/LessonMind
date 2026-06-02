package com.example.lessonai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/**
 * Knife4j / OpenAPI 文档配置。
 *
 * <p>启动后可访问 /doc.html 查看接口文档，便于调试上传、查询、预览和解析接口。</p>
 */
public class Knife4jConfig {

    /**
     * 定义 OpenAPI 基础信息。
     */
    @Bean
    public OpenAPI lessonAiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("教案文件上传与AI解析接口")
                        .description("教案文件上传、列表查询、详情查询和AI辅助解析模块")
                        .version("1.0.0"));
    }
}
