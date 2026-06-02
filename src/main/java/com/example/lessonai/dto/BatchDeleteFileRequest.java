package com.example.lessonai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 批量删除文件请求。
 */
@Data
@Schema(description = "批量删除文件请求")
public class BatchDeleteFileRequest {

    /**
     * 要删除的文件 ID 列表。
     */
    @Schema(description = "文件ID列表")
    private List<Long> ids;
}
