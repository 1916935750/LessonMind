package com.example.lessonai.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
/**
 * AI 解析服务标准返回对象。
 *
 * <p>不管是 mock AI 还是真实大模型，都应输出该结构，业务层再负责落库和转换为前端 VO。</p>
 */
public class AiLessonParseResultDTO {

    private String title;

    private String grade;

    private String subject;

    private List<String> objectives;

    private List<String> keywords;

    private String summary;
}
