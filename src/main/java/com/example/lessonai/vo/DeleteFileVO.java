package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 删除文件响应对象。
 */
@Data
@Builder
@Schema(description = "删除文件响应")
public class DeleteFileVO {

    /**
     * 成功删除的记录数。
     */
    @Schema(description = "成功删除数量")
    private Integer deletedCount;

    /**
     * 删除的文件 ID。
     */
    @Schema(description = "已删除文件ID")
    private List<Long> deletedIds;
}
