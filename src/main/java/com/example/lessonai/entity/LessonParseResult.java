package com.example.lessonai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lesson_parse_result")
/**
 * 教案 AI 解析结果实体，对应数据库表 lesson_parse_result。
 *
 * <p>一个文件最多对应一条解析结果记录，通过 fileId 建立关联。
 * objectives 和 keywords 以 JSON 字符串保存，返回给前端时再转换为数组。</p>
 */
public class LessonParseResult {

    @TableId(type = IdType.ASSIGN_ID)
    /**
     * 主键 ID。
     */
    private Long id;

    /**
     * 对应 lesson_file.id。
     */
    private Long fileId;

    /**
     * AI 解析出的教案标题。
     */
    private String title;

    /**
     * AI 解析出的年级。
     */
    private String grade;

    /**
     * AI 解析出的学科。
     */
    private String subject;

    /**
     * 教学目标 JSON 字符串。
     */
    private String objectives;

    /**
     * 关键词 JSON 字符串。
     */
    private String keywords;

    /**
     * 100 字以内摘要。
     */
    private String summary;

    /**
     * 解析耗时，单位毫秒。
     */
    private Long durationMs;

    /**
     * 使用的模型名称，mock 模式下为配置中的 mock 模型名。
     */
    private String modelName;

    /**
     * 是否为 mock 解析。
     */
    private Boolean isMock;

    /**
     * 解析状态：PARSING、PARSED、FAILED。
     */
    private String status;

    /**
     * 解析失败原因。
     */
    private String failureReason;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;
}
