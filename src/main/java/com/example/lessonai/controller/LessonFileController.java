package com.example.lessonai.controller;

import com.example.lessonai.common.ApiResponse;
import com.example.lessonai.common.PageResponse;
import com.example.lessonai.dto.BatchDeleteFileRequest;
import com.example.lessonai.dto.FilePreviewDTO;
import com.example.lessonai.service.LessonFileService;
import com.example.lessonai.vo.DeleteFileVO;
import com.example.lessonai.vo.FileUploadVO;
import com.example.lessonai.vo.LessonFileDetailVO;
import com.example.lessonai.vo.LessonFileListVO;
import com.example.lessonai.vo.ParseTaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "教案文件管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
/**
 * 教案文件 REST 控制器。
 *
 * <p>Controller 只负责接收 HTTP 请求、调用 Service、组装 HTTP 响应。
 * 文件校验、状态判断、落库和 AI 解析等业务逻辑都放在 Service 层。</p>
 */
public class LessonFileController {

    private final LessonFileService lessonFileService;

    /**
     * 上传教案文件。
     *
     * <p>请求类型为 multipart/form-data。
     * 支持 PDF、DOC、DOCX，最大文件大小由 application.yml 和业务代码共同限制为 50MB。</p>
     */
    @Operation(summary = "上传教案文件", description = "仅支持PDF、DOC、DOCX，最大50MB")
    @PostMapping("/upload")
    public ApiResponse<FileUploadVO> upload(
            @Parameter(description = "教案文件", required = true)
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        return ApiResponse.success("上传成功", lessonFileService.uploadFile(file, request));
    }

    /**
     * 分页查询文件列表。
     *
     * <p>用于前端工作台、文件列表和解析中心展示已上传文件。</p>
     */
    @Operation(summary = "分页查询文件列表")
    @GetMapping
    public ApiResponse<PageResponse<LessonFileListVO>> pageFiles(
            @Parameter(description = "页码，从1开始")
            @RequestParam(defaultValue = "1") long page,
            @Parameter(description = "每页大小，最大100")
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        return ApiResponse.success(lessonFileService.pageFiles(page, size, request));
    }

    /**
     * 查询文件详情。
     *
     * <p>如果文件已经解析或解析失败，会同时返回 lesson_parse_result 中的解析结果。</p>
     */
    @Operation(summary = "查询文件详情和解析状态")
    @GetMapping("/{id}")
    public ApiResponse<LessonFileDetailVO> detail(
            @Parameter(description = "文件ID", required = true)
            @PathVariable Long id,
            HttpServletRequest request) {
        return ApiResponse.success(lessonFileService.getFileDetail(id, request));
    }

    /**
     * 预览文件。
     *
     * <p>PDF 可以在前端 iframe 中直接展示；
     * DOC/DOCX 是否能直接打开取决于浏览器和本机环境，一般会下载或交给系统应用处理。</p>
     */
    @Operation(summary = "预览文件", description = "PDF可在浏览器内嵌预览，DOC/DOCX会按浏览器能力打开或下载")
    @GetMapping("/{id}/preview")
    public ResponseEntity<Resource> preview(
            @Parameter(description = "文件ID", required = true)
            @PathVariable Long id,
            HttpServletRequest request) {
        FilePreviewDTO preview = lessonFileService.getFilePreview(id, request);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(preview.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(preview.getOriginalName())
                        .build()
                        .toString())
                .body(preview.getResource());
    }

    /**
     * 发起 AI 解析。
     *
     * <p>当前是同步解析：接口会等待 mock AI 完成后返回解析结果。
     * 后续如果接入真实大模型并且耗时较长，可以改造成异步任务。</p>
     */
    @Operation(summary = "发起AI解析任务", description = "当前为同步mock解析，成功后直接返回解析结果")
    @PostMapping("/{id}/parse")
    public ApiResponse<ParseTaskVO> parse(
            @Parameter(description = "文件ID", required = true)
            @PathVariable Long id,
            HttpServletRequest request) {
        return ApiResponse.success("解析完成", lessonFileService.parseFile(id, request));
    }

    /**
     * 删除单个文件。
     *
     * <p>会同时删除解析结果和本地文件，解析中的文件不允许删除。</p>
     */
    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    public ApiResponse<DeleteFileVO> delete(
            @Parameter(description = "文件ID", required = true)
            @PathVariable Long id,
            HttpServletRequest request) {
        return ApiResponse.success("删除成功", lessonFileService.deleteFile(id, request));
    }

    /**
     * 批量删除文件。
     */
    @Operation(summary = "批量删除文件")
    @PostMapping("/batch-delete")
    public ApiResponse<DeleteFileVO> batchDelete(
            @RequestBody BatchDeleteFileRequest deleteRequest,
            HttpServletRequest request) {
        return ApiResponse.success("批量删除成功", lessonFileService.batchDeleteFiles(deleteRequest.getIds(), request));
    }
}
