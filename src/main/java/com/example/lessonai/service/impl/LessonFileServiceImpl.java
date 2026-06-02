package com.example.lessonai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.lessonai.common.AuthContext;
import com.example.lessonai.common.PageResponse;
import com.example.lessonai.config.LessonProperties;
import com.example.lessonai.dto.AiLessonParseRequest;
import com.example.lessonai.dto.AiLessonParseResultDTO;
import com.example.lessonai.dto.FilePreviewDTO;
import com.example.lessonai.entity.LessonFile;
import com.example.lessonai.entity.LessonParseResult;
import com.example.lessonai.enums.FileStatusEnum;
import com.example.lessonai.exception.BusinessException;
import com.example.lessonai.mapper.LessonFileMapper;
import com.example.lessonai.mapper.LessonParseResultMapper;
import com.example.lessonai.service.AiLessonParserService;
import com.example.lessonai.service.LessonFileService;
import com.example.lessonai.service.OperationLogService;
import com.example.lessonai.vo.FileUploadVO;
import com.example.lessonai.vo.DeleteFileVO;
import com.example.lessonai.vo.LessonFileDetailVO;
import com.example.lessonai.vo.LessonFileListVO;
import com.example.lessonai.vo.LessonParseResultVO;
import com.example.lessonai.vo.ParseTaskVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
/**
 * 教案文件业务实现类。
 *
 * <p>该类承载核心业务流程：
 * 上传校验、本地文件保存、元信息入库、分页查询、详情查询、文件预览、AI 解析和解析结果落库。</p>
 */
public class LessonFileServiceImpl implements LessonFileService {

    /**
     * 业务层再次限制文件大小，避免只依赖 Spring Multipart 配置。
     */
    private static final long MAX_FILE_SIZE = 50L * 1024 * 1024;

    /**
     * 允许上传的文件后缀。
     */
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "doc", "docx");

    /**
     * 允许上传的基础 Content-Type。
     *
     * <p>部分浏览器或系统上传 Office 文件时可能给出 application/octet-stream，
     * 因此前端演示场景下也做兼容，但仍会同时校验文件后缀。</p>
     */
    private static final Set<String> SUPPORTED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/octet-stream"
    );
    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };

    private final LessonFileMapper lessonFileMapper;
    private final LessonParseResultMapper lessonParseResultMapper;
    private final AiLessonParserService aiLessonParserService;
    private final LessonProperties lessonProperties;
    private final ObjectMapper objectMapper;
    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 上传教案文件。
     *
     * <p>处理顺序：
     * 1. 校验文件是否为空、上传人、大小、后缀和 Content-Type；
     * 2. 使用 UUID 生成服务端存储文件名；
     * 3. 自动创建上传目录并保存文件；
     * 4. 将文件元信息写入 lesson_file 表；
     * 5. 返回文件 ID、文件名、状态和上传时间。</p>
     */
    public FileUploadVO uploadFile(MultipartFile file, HttpServletRequest request) {
        String uploader = AuthContext.getUsername();
        validateUpload(file, uploader);

        String originalName = getCleanOriginalName(file);
        String extension = getExtension(originalName);
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path uploadRoot = Paths.get(lessonProperties.getUploadDir()).toAbsolutePath().normalize();
        Path targetPath = uploadRoot.resolve(storedName).normalize();
        if (!targetPath.startsWith(uploadRoot)) {
            throw new BusinessException("文件存储路径不合法");
        }

        try {
            Files.createDirectories(uploadRoot);
            file.transferTo(targetPath);
        } catch (IOException ex) {
            log.error("保存上传文件失败", ex);
            throw new BusinessException(500, "保存上传文件失败");
        }

        LocalDateTime now = LocalDateTime.now();
        LessonFile lessonFile = new LessonFile();
        lessonFile.setOriginalName(originalName);
        lessonFile.setStoredName(storedName);
        lessonFile.setFileType(extension.toUpperCase(Locale.ROOT));
        lessonFile.setFileSize(file.getSize());
        lessonFile.setUploader(uploader.trim());
        lessonFile.setUploadTime(now);
        lessonFile.setStatus(FileStatusEnum.UPLOADED.name());
        lessonFile.setFilePath(targetPath.toString());
        lessonFile.setCreatedTime(now);
        lessonFile.setUpdatedTime(now);
        lessonFileMapper.insert(lessonFile);
        operationLogService.record("UPLOAD_FILE", lessonFile.getId(), "上传教案文件：" + lessonFile.getOriginalName(), request);

        return FileUploadVO.builder()
                .fileId(lessonFile.getId())
                .fileName(lessonFile.getOriginalName())
                .status(lessonFile.getStatus())
                .uploadTime(lessonFile.getUploadTime())
                .build();
    }

    @Override
    /**
     * 分页查询文件列表。
     *
     * <p>页码最小为 1，每页大小限制在 1 到 100 之间，防止前端传入过大 size 造成查询压力。</p>
     */
    public PageResponse<LessonFileListVO> pageFiles(long page, long size, HttpServletRequest request) {
        long current = Math.max(page, 1);
        long pageSize = Math.min(Math.max(size, 1), 100);
        Page<LessonFile> resultPage = lessonFileMapper.selectPage(
                Page.of(current, pageSize),
                new LambdaQueryWrapper<LessonFile>()
                        .orderByDesc(LessonFile::getUploadTime)
                        .orderByDesc(LessonFile::getId)
        );
        List<LessonFileListVO> records = resultPage.getRecords().stream()
                .map(this::toListVO)
                .toList();
        operationLogService.record("LIST_FILES", null, "分页查询文件列表", request);
        return new PageResponse<>(resultPage.getCurrent(), resultPage.getSize(),
                resultPage.getTotal(), resultPage.getPages(), records);
    }

    @Override
    /**
     * 查询文件详情。
     *
     * <p>如果已经存在解析结果，则一起返回；如果还未解析，parseResult 为 null。</p>
     */
    public LessonFileDetailVO getFileDetail(Long id, HttpServletRequest request) {
        LessonFile lessonFile = findLessonFile(id);
        LessonParseResult parseResult = findParseResult(id);
        operationLogService.record("VIEW_FILE_DETAIL", id, "查看文件详情：" + lessonFile.getOriginalName(), request);
        return toDetailVO(lessonFile, parseResult);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 发起 AI 解析任务。
     *
     * <p>当前实现为同步解析，接口会等待 AI 服务返回。
     * 状态流转为：UPLOADED/FAILED -> PARSING -> PARSED 或 FAILED。</p>
     */
    public ParseTaskVO parseFile(Long id, HttpServletRequest request) {
        LessonFile lessonFile = findLessonFile(id);
        validateParseStatus(lessonFile);
        operationLogService.record("START_PARSE", id, "发起AI解析：" + lessonFile.getOriginalName(), request);

        LocalDateTime now = LocalDateTime.now();
        lessonFile.setStatus(FileStatusEnum.PARSING.name());
        lessonFile.setUpdatedTime(now);
        lessonFileMapper.updateById(lessonFile);

        LessonParseResult parseResult = findParseResult(id);
        boolean createResult = parseResult == null;
        if (createResult) {
            parseResult = new LessonParseResult();
            parseResult.setFileId(id);
            parseResult.setCreateTime(now);
        }
        parseResult.setStatus(FileStatusEnum.PARSING.name());
        parseResult.setModelName(lessonProperties.getAi().getModelName());
        parseResult.setIsMock(lessonProperties.getAi().isMock());
        parseResult.setFailureReason(null);
        parseResult.setUpdateTime(now);
        saveParseResult(parseResult, createResult);

        long startTime = System.currentTimeMillis();
        try {
            // 调用 AI 解析服务。当前默认注入 MockAiLessonParserService，后续可替换为真实大模型实现。
            AiLessonParseResultDTO aiResult = aiLessonParserService.parse(AiLessonParseRequest.builder()
                    .fileId(lessonFile.getId())
                    .originalName(lessonFile.getOriginalName())
                    .filePath(lessonFile.getFilePath())
                    .fileType(lessonFile.getFileType())
                    .fileSize(lessonFile.getFileSize())
                    .build());
            long durationMs = System.currentTimeMillis() - startTime;
            // AI 返回成功后，补齐解析结果字段并更新解析结果表。
            fillParsedResult(parseResult, aiResult, durationMs);
            lessonParseResultMapper.updateById(parseResult);

            // 文件主表状态同步改为 PARSED，方便列表页直接展示解析状态。
            lessonFile.setStatus(FileStatusEnum.PARSED.name());
            lessonFile.setUpdatedTime(LocalDateTime.now());
            lessonFileMapper.updateById(lessonFile);
        } catch (Exception ex) {
            long durationMs = System.currentTimeMillis() - startTime;
            log.error("AI解析失败，fileId={}", id, ex);

            // 失败原因写入解析结果表，前端详情页可展示 failureReason。
            parseResult.setStatus(FileStatusEnum.FAILED.name());
            parseResult.setDurationMs(durationMs);
            parseResult.setFailureReason(truncate(ex.getMessage(), 500));
            parseResult.setUpdateTime(LocalDateTime.now());
            lessonParseResultMapper.updateById(parseResult);

            // 文件主表状态同步改为 FAILED，允许用户重新发起解析。
            lessonFile.setStatus(FileStatusEnum.FAILED.name());
            lessonFile.setUpdatedTime(LocalDateTime.now());
            lessonFileMapper.updateById(lessonFile);
        }

        LessonParseResult latestResult = findParseResult(id);
        operationLogService.record("FINISH_PARSE", id, "AI解析结束，状态：" + latestResult.getStatus(), request);
        return ParseTaskVO.builder()
                .fileId(id)
                .status(latestResult.getStatus())
                .parseResult(toParseResultVO(latestResult))
                .durationMs(latestResult.getDurationMs())
                .isMock(latestResult.getIsMock())
                .build();
    }

    @Override
    /**
     * 获取文件预览资源。
     *
     * <p>该方法只返回资源和响应元信息，真正的 HTTP 响应头由 Controller 设置。</p>
     */
    public FilePreviewDTO getFilePreview(Long id, HttpServletRequest request) {
        LessonFile lessonFile = findLessonFile(id);
        Path filePath = Paths.get(lessonFile.getFilePath()).toAbsolutePath().normalize();
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new BusinessException(404, "本地文件不存在，可能已被删除或移动");
        }
        operationLogService.record("PREVIEW_FILE", id, "预览文件：" + lessonFile.getOriginalName(), request);
        return FilePreviewDTO.builder()
                .resource(new FileSystemResource(filePath))
                .originalName(lessonFile.getOriginalName())
                .contentType(resolveContentType(lessonFile.getFileType()))
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 删除单个文件。
     *
     * <p>删除顺序很重要：lesson_parse_result 通过 file_id 关联 lesson_file，
     * 因此必须先删除解析结果，再删除文件主记录。最后尝试删除本地文件。</p>
     */
    public DeleteFileVO deleteFile(Long id, HttpServletRequest request) {
        return batchDeleteFiles(List.of(id), request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 批量删除文件。
     *
     * <p>解析中的文件不允许删除，避免出现前端仍在等待解析但记录已消失的状态。
     * 本地文件删除失败只记录 warning，不阻断数据库删除，避免因为磁盘文件已丢失导致无法清理记录。</p>
     */
    public DeleteFileVO batchDeleteFiles(List<Long> ids, HttpServletRequest request) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的文件");
        }
        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(ids));
        List<Long> deletedIds = new ArrayList<>();

        for (Long id : uniqueIds) {
            LessonFile lessonFile = findLessonFile(id);
            if (FileStatusEnum.PARSING.name().equals(lessonFile.getStatus())) {
                throw new BusinessException("文件正在解析中，不能删除：" + lessonFile.getOriginalName());
            }

            LessonParseResult parseResult = findParseResult(id);
            if (parseResult != null) {
                lessonParseResultMapper.deleteById(parseResult.getId());
            }
            lessonFileMapper.deleteById(id);
            deleteLocalFileQuietly(lessonFile);
            deletedIds.add(id);
            operationLogService.record("DELETE_FILE", id, "删除文件：" + lessonFile.getOriginalName(), request);
        }

        return DeleteFileVO.builder()
                .deletedCount(deletedIds.size())
                .deletedIds(deletedIds)
                .build();
    }

    /**
     * 上传参数校验。
     *
     * <p>同时校验文件后缀和 Content-Type，避免明显不符合要求的文件进入存储流程。
     * 这里只做基础判断，不做深度文件格式解析。</p>
     */
    private void validateUpload(MultipartFile file, String uploader) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (!StringUtils.hasText(uploader)) {
            throw new BusinessException("上传人不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过50MB");
        }
        String originalName = getCleanOriginalName(file);
        if (!StringUtils.hasText(originalName) || originalName.contains("..")) {
            throw new BusinessException("文件名不合法");
        }
        String extension = getExtension(originalName);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持PDF、DOC、DOCX文件");
        }
        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType)
                || !SUPPORTED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BusinessException("文件Content-Type不支持");
        }
    }

    /**
     * 获取文件后缀并转为小写。
     */
    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new BusinessException("文件缺少后缀名");
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 获取清理后的原始文件名。
     *
     * <p>StringUtils.cleanPath 会规范路径分隔符，后续还会拒绝包含 ".." 的文件名，
     * 防止路径穿越风险。</p>
     */
    private String getCleanOriginalName(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new BusinessException("文件名不能为空");
        }
        return StringUtils.cleanPath(originalFilename);
    }

    /**
     * 根据文件 ID 查询文件，不存在则抛出业务异常。
     */
    private LessonFile findLessonFile(Long id) {
        if (id == null) {
            throw new BusinessException("文件ID不能为空");
        }
        LessonFile lessonFile = lessonFileMapper.selectById(id);
        if (lessonFile == null) {
            throw new BusinessException(404, "文件不存在");
        }
        return lessonFile;
    }

    /**
     * 查询某个文件对应的解析结果。
     *
     * <p>数据库通过 file_id 唯一索引保证一个文件最多只有一条解析结果。</p>
     */
    private LessonParseResult findParseResult(Long fileId) {
        return lessonParseResultMapper.selectOne(new LambdaQueryWrapper<LessonParseResult>()
                .eq(LessonParseResult::getFileId, fileId)
                .last("LIMIT 1"));
    }

    /**
     * 校验当前文件状态是否允许解析。
     *
     * <p>允许 UPLOADED 和 FAILED 发起解析；
     * PARSING 表示正在处理，不允许重复提交；
     * PARSED 表示已成功解析，不允许重复解析。</p>
     */
    private void validateParseStatus(LessonFile lessonFile) {
        String status = lessonFile.getStatus();
        if (FileStatusEnum.PARSING.name().equals(status)) {
            throw new BusinessException("文件正在解析中，请稍后查询结果");
        }
        if (FileStatusEnum.PARSED.name().equals(status)) {
            throw new BusinessException("文件已解析成功，不允许重复解析");
        }
        if (!FileStatusEnum.UPLOADED.name().equals(status) && !FileStatusEnum.FAILED.name().equals(status)) {
            throw new BusinessException("当前文件状态不允许解析");
        }
    }

    /**
     * 新增或更新解析结果。
     */
    private void saveParseResult(LessonParseResult parseResult, boolean createResult) {
        if (createResult) {
            lessonParseResultMapper.insert(parseResult);
        } else {
            lessonParseResultMapper.updateById(parseResult);
        }
    }

    /**
     * 将 AI 返回结果填充到数据库实体。
     *
     * <p>objectives 和 keywords 是列表结构，数据库中使用 JSON 字符串保存。</p>
     */
    private void fillParsedResult(LessonParseResult parseResult, AiLessonParseResultDTO aiResult, long durationMs)
            throws JsonProcessingException {
        parseResult.setTitle(aiResult.getTitle());
        parseResult.setGrade(aiResult.getGrade());
        parseResult.setSubject(aiResult.getSubject());
        parseResult.setObjectives(objectMapper.writeValueAsString(aiResult.getObjectives()));
        parseResult.setKeywords(objectMapper.writeValueAsString(aiResult.getKeywords()));
        parseResult.setSummary(aiResult.getSummary());
        parseResult.setDurationMs(durationMs);
        parseResult.setModelName(lessonProperties.getAi().getModelName());
        parseResult.setIsMock(lessonProperties.getAi().isMock());
        parseResult.setStatus(FileStatusEnum.PARSED.name());
        parseResult.setFailureReason(null);
        parseResult.setUpdateTime(LocalDateTime.now());
    }

    /**
     * 转换文件列表 VO。
     */
    private LessonFileListVO toListVO(LessonFile lessonFile) {
        return LessonFileListVO.builder()
                .id(lessonFile.getId())
                .originalName(lessonFile.getOriginalName())
                .fileType(lessonFile.getFileType())
                .fileSize(lessonFile.getFileSize())
                .uploader(lessonFile.getUploader())
                .uploadTime(lessonFile.getUploadTime())
                .status(lessonFile.getStatus())
                .build();
    }

    /**
     * 根据文件类型返回预览接口的 Content-Type。
     */
    private String resolveContentType(String fileType) {
        if ("PDF".equalsIgnoreCase(fileType)) {
            return "application/pdf";
        }
        if ("DOC".equalsIgnoreCase(fileType)) {
            return "application/msword";
        }
        if ("DOCX".equalsIgnoreCase(fileType)) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        return "application/octet-stream";
    }

    /**
     * 尝试删除本地文件。
     *
     * <p>数据库记录删除是主流程；如果本地文件已经不存在或删除失败，只记录日志，方便后续排查。</p>
     */
    private void deleteLocalFileQuietly(LessonFile lessonFile) {
        try {
            if (StringUtils.hasText(lessonFile.getFilePath())) {
                Files.deleteIfExists(Paths.get(lessonFile.getFilePath()).toAbsolutePath().normalize());
            }
        } catch (IOException ex) {
            log.warn("删除本地文件失败，fileId={}, path={}", lessonFile.getId(), lessonFile.getFilePath(), ex);
        }
    }

    /**
     * 转换文件详情 VO。
     */
    private LessonFileDetailVO toDetailVO(LessonFile lessonFile, LessonParseResult parseResult) {
        return LessonFileDetailVO.builder()
                .id(lessonFile.getId())
                .originalName(lessonFile.getOriginalName())
                .storedName(lessonFile.getStoredName())
                .fileType(lessonFile.getFileType())
                .fileSize(lessonFile.getFileSize())
                .uploader(lessonFile.getUploader())
                .uploadTime(lessonFile.getUploadTime())
                .status(lessonFile.getStatus())
                .filePath(lessonFile.getFilePath())
                .parseResult(toParseResultVO(parseResult))
                .build();
    }

    /**
     * 转换解析结果 VO。
     *
     * <p>这里会把数据库中的 JSON 字符串转换回 List，前端可以直接按数组渲染。</p>
     */
    private LessonParseResultVO toParseResultVO(LessonParseResult parseResult) {
        if (parseResult == null) {
            return null;
        }
        return LessonParseResultVO.builder()
                .id(parseResult.getId())
                .fileId(parseResult.getFileId())
                .title(parseResult.getTitle())
                .grade(parseResult.getGrade())
                .subject(parseResult.getSubject())
                .objectives(readStringList(parseResult.getObjectives()))
                .keywords(readStringList(parseResult.getKeywords()))
                .summary(parseResult.getSummary())
                .durationMs(parseResult.getDurationMs())
                .modelName(parseResult.getModelName())
                .isMock(parseResult.getIsMock())
                .status(parseResult.getStatus())
                .failureReason(parseResult.getFailureReason())
                .createTime(parseResult.getCreateTime())
                .updateTime(parseResult.getUpdateTime())
                .build();
    }

    /**
     * 将 JSON 字符串读取为字符串列表。
     *
     * <p>如果历史数据格式异常，为避免接口整体失败，这里记录 warning 并返回空列表。</p>
     */
    private List<String> readStringList(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (JsonProcessingException ex) {
            log.warn("JSON数组字段解析失败：{}", json, ex);
            return List.of();
        }
    }

    /**
     * 截断过长错误信息，避免超过数据库字段长度。
     */
    private String truncate(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return "AI解析失败";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
