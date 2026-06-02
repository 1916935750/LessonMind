package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "文件上传响应")
/**
 * 文件上传接口返回对象。
 *
 * <p>上传成功后前端会使用 fileId 立即查询详情或跳转到详情页。
 * 由于后端已配置 Long 转字符串，fileId 返回到前端时不会发生精度丢失。</p>
 */
public class FileUploadVO {

    @Schema(description = "文件ID")
    private Long fileId;

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "文件状态")
    private String status;

    @Schema(description = "上传时间")
    private LocalDateTime uploadTime;
}
