package com.example.lessonai.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页响应")
/**
 * 通用分页响应结构。
 *
 * <p>MyBatis-Plus 的分页对象包含较多框架字段，这里转换为前端更容易消费的结构：
 * 当前页、每页大小、总条数、总页数和当前页数据。</p>
 */
public class PageResponse<T> {

    @Schema(description = "当前页")
    private Long page;

    @Schema(description = "每页大小")
    private Long size;

    @Schema(description = "总条数")
    private Long total;

    @Schema(description = "总页数")
    private Long pages;

    @Schema(description = "数据列表")
    private List<T> records;
}
