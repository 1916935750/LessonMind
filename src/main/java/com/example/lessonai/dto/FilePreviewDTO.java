package com.example.lessonai.dto;

import lombok.Builder;
import lombok.Data;
import org.springframework.core.io.Resource;

@Data
@Builder
/**
 * 文件预览响应的内部 DTO。
 *
 * <p>文件预览接口返回的是 Resource 二进制流，因此不使用 ApiResponse 包装。
 * Controller 根据该对象设置响应 Content-Type 和 Content-Disposition。</p>
 */
public class FilePreviewDTO {

    private Resource resource;

    private String originalName;

    private String contentType;
}
