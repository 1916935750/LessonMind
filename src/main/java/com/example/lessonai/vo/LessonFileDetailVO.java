package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "文件详情")
/**
 * 文件详情返回对象。
 *
 * <p>详情页需要同时展示文件元信息和解析结果，因此该 VO 内部嵌套 LessonParseResultVO。
 * 如果文件尚未解析，parseResult 为 null。</p>
 */
public class LessonFileDetailVO {

    @Schema(description = "文件ID")
    private Long id;

    @Schema(description = "原始文件名")
    private String originalName;

    @Schema(description = "存储文件名")
    private String storedName;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "文件大小，单位字节")
    private Long fileSize;

    @Schema(description = "上传人")
    private String uploader;

    @Schema(description = "上传时间")
    private LocalDateTime uploadTime;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "文件路径")
    private String filePath;

    @Schema(description = "解析结果")
    private LessonParseResultVO parseResult;
}
