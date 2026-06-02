package com.example.lessonai.service;

import com.example.lessonai.dto.AiLessonParseRequest;
import com.example.lessonai.dto.AiLessonParseResultDTO;

public interface AiLessonParserService {

    /**
     * 解析教案文件并返回标准结构。
     *
     * <p>该接口是 AI 能力扩展点。mock 实现用于本地演示；
     * 真实实现可以读取文件内容、调用大模型 API，然后把模型输出映射为 AiLessonParseResultDTO。</p>
     *
     * @param request 文件元信息和本地路径
     * @return 标准化的教案解析结果
     */
    AiLessonParseResultDTO parse(AiLessonParseRequest request);
}
