package com.example.lessonai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体，对应 operation_log 表。
 *
 * <p>用于记录登录、注册、上传、预览和解析等关键操作，便于后续审计和排查问题。</p>
 */
@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String username;

    private String action;

    private Long targetId;

    private String detail;

    private String ip;

    private String userAgent;

    private LocalDateTime createTime;
}
