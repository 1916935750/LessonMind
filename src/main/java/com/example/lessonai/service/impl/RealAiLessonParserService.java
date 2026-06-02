package com.example.lessonai.service.impl;

import com.example.lessonai.dto.AiLessonParseRequest;
import com.example.lessonai.dto.AiLessonParseResultDTO;
import com.example.lessonai.exception.BusinessException;
import com.example.lessonai.service.AiLessonParserService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "lesson.ai", name = "mock", havingValue = "false")
/**
 * 真实 AI 解析服务占位实现。
 *
 * <p>当配置 lesson.ai.mock=false 时，Spring 会启用该 Bean。
 * 目前项目未接入真实大模型 API，因此这里明确抛出业务异常，提醒开发者补充实现。</p>
 */
public class RealAiLessonParserService implements AiLessonParserService {

    /**
     * 真实大模型解析入口。
     *
     * <p>后续可在这里接入 OpenAI、通义千问、文心一言、Kimi 等模型：
     * 读取文件内容 -> 构造 prompt -> 调用模型 -> 解析模型输出 -> 返回 DTO。</p>
     */
    @Override
    public AiLessonParseResultDTO parse(AiLessonParseRequest request) {
        throw new BusinessException("真实AI解析服务尚未配置，请实现AiLessonParserService后再关闭mock模式");
    }
}
