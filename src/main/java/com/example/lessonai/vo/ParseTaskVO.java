package com.example.lessonai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "AI解析任务响应")
/**
 * 发起解析接口返回对象。
 *
 * <p>当前解析接口为同步返回，parseResult 会在解析完成后直接返回。
 * 如果未来改成异步任务，可以在该对象中扩展 taskId 或进度字段。</p>
 */
public class ParseTaskVO {

    @Schema(description = "文件ID")
    private Long fileId;

    @Schema(description = "解析状态")
    private String status;

    @Schema(description = "解析结果")
    private LessonParseResultVO parseResult;

    @Schema(description = "解析耗时，单位毫秒")
    private Long durationMs;

    @Schema(description = "是否mock")
    private Boolean isMock;
}
