package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "文件列表项")
/**
 * 文件列表项返回对象。
 *
 * <p>用于文件分页列表、工作台最近上传和解析中心文件列表。
 * 只返回列表展示所需字段，不包含本地文件路径等敏感或冗余信息。</p>
 */
public class LessonFileListVO {

    @Schema(description = "文件ID")
    private Long id;

    @Schema(description = "原始文件名")
    private String originalName;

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
}
