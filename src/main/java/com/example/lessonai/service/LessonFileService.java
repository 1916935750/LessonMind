package com.example.lessonai.service;

import com.example.lessonai.common.PageResponse;
import com.example.lessonai.dto.FilePreviewDTO;
import com.example.lessonai.vo.FileUploadVO;
import com.example.lessonai.vo.DeleteFileVO;
import com.example.lessonai.vo.LessonFileDetailVO;
import com.example.lessonai.vo.LessonFileListVO;
import com.example.lessonai.vo.ParseTaskVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

public interface LessonFileService {

    /**
     * 上传文件并保存元信息。
     */
    FileUploadVO uploadFile(MultipartFile file, HttpServletRequest request);

    /**
     * 分页查询文件列表。
     */
    PageResponse<LessonFileListVO> pageFiles(long page, long size, HttpServletRequest request);

    /**
     * 查询文件详情，并附带解析结果。
     */
    LessonFileDetailVO getFileDetail(Long id, HttpServletRequest request);

    /**
     * 发起 AI 解析任务。
     */
    ParseTaskVO parseFile(Long id, HttpServletRequest request);

    /**
     * 获取文件预览资源。
     */
    FilePreviewDTO getFilePreview(Long id, HttpServletRequest request);

    /**
     * 删除单个文件记录、解析结果和本地文件。
     */
    DeleteFileVO deleteFile(Long id, HttpServletRequest request);

    /**
     * 批量删除文件记录、解析结果和本地文件。
     */
    DeleteFileVO batchDeleteFiles(java.util.List<Long> ids, HttpServletRequest request);
}
