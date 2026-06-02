package com.example.lessonai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lesson_file")
/**
 * 教案文件实体，对应数据库表 lesson_file。
 *
 * <p>该表只保存文件元信息，不保存文件二进制内容。
 * 文件实际内容保存到本地磁盘，数据库通过 filePath 记录路径。</p>
 */
public class LessonFile {

    @TableId(type = IdType.ASSIGN_ID)
    /**
     * 主键 ID，由 MyBatis-Plus 雪花算法生成。
     */
    private Long id;

    /**
     * 用户上传时的原始文件名。
     */
    private String originalName;

    /**
     * 服务端保存时生成的文件名，使用 UUID 避免重名覆盖。
     */
    private String storedName;

    /**
     * 文件类型，例如 PDF、DOC、DOCX。
     */
    private String fileType;

    /**
     * 文件大小，单位字节。
     */
    private Long fileSize;

    /**
     * 上传人。
     */
    private String uploader;

    /**
     * 上传时间。
     */
    private LocalDateTime uploadTime;

    /**
     * 文件状态：UPLOADED、PARSING、PARSED、FAILED。
     */
    private String status;

    /**
     * 文件在本地磁盘上的完整路径。
     */
    private String filePath;

    /**
     * 记录创建时间。
     */
    private LocalDateTime createdTime;

    /**
     * 记录最后更新时间。
     */
    private LocalDateTime updatedTime;
}
