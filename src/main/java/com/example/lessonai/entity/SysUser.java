package com.example.lessonai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体，对应 sys_user 表。
 *
 * <p>密码不保存明文，而是保存盐值和哈希值。登录时用相同算法计算哈希后进行比对。</p>
 */
@Data
@TableName("sys_user")
public class SysUser {

    /**
     * 用户 ID。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 登录账号，要求唯一。
     */
    private String username;

    /**
     * 密码盐。
     */
    private String passwordSalt;

    /**
     * 密码哈希。
     */
    private String passwordHash;

    /**
     * 昵称，用于前端展示。
     */
    private String nickname;

    /**
     * 用户状态：ENABLED 表示启用。
     */
    private String status;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 更新时间。
     */
    private LocalDateTime updateTime;
}
