package com.example.lessonai.enums;

import lombok.Getter;

@Getter
/**
 * 文件及解析任务状态枚举。
 *
 * <p>文件上传后进入 UPLOADED；发起解析时进入 PARSING；
 * 解析成功进入 PARSED；解析异常进入 FAILED。</p>
 */
public enum FileStatusEnum {
    UPLOADED("已上传"),
    PARSING("解析中"),
    PARSED("解析成功"),
    FAILED("解析失败");

    private final String description;

    FileStatusEnum(String description) {
        this.description = description;
    }
}
