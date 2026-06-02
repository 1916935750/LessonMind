package com.example.lessonai;

import com.example.lessonai.config.LessonProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LessonProperties.class)
/**
 * 教案 AI 解析系统启动类。
 *
 * <p>本项目采用前后端分离结构，后端负责：
 * 文件上传、本地存储、文件元信息入库、AI 解析任务、解析结果入库和文件预览。</p>
 */
public class LessonAiApplication {

    /**
     * Spring Boot 应用入口。
     */
    public static void main(String[] args) {
        SpringApplication.run(LessonAiApplication.class, args);
    }
}
