package com.example.lessonai.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
/**
 * AI 解析服务入参。
 *
 * <p>业务层把文件元信息封装为该对象传给 AiLessonParserService。
 * 后续接入真实大模型时，可以在实现类中根据 filePath 读取文件内容并构造 prompt。</p>
 */
public class AiLessonParseRequest {

    private Long fileId;

    private String originalName;

    private String filePath;

    private String fileType;

    private Long fileSize;
}
