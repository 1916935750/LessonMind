package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "AI解析结果")
/**
 * AI 解析结果返回对象。
 *
 * <p>数据库中 objectives 和 keywords 是 JSON 字符串，
 * Service 转换为 List 后再通过该 VO 返回给前端。</p>
 */
public class LessonParseResultVO {

    @Schema(description = "解析结果ID")
    private Long id;

    @Schema(description = "文件ID")
    private Long fileId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "年级")
    private String grade;

    @Schema(description = "学科")
    private String subject;

    @Schema(description = "教学目标")
    private List<String> objectives;

    @Schema(description = "关键词")
    private List<String> keywords;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "解析耗时，单位毫秒")
    private Long durationMs;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "是否mock")
    private Boolean isMock;

    @Schema(description = "解析状态")
    private String status;

    @Schema(description = "失败原因")
    private String failureReason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
