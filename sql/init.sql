CREATE DATABASE IF NOT EXISTS lesson_ai DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE lesson_ai;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT NOT NULL PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '账号',
    password_salt VARCHAR(64) NOT NULL COMMENT '密码盐',
    password_hash VARCHAR(128) NOT NULL COMMENT '密码哈希',
    nickname VARCHAR(100) NOT NULL COMMENT '昵称',
    status VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '用户状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_sys_user_username (username),
    KEY idx_sys_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT NOT NULL PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NULL COMMENT '用户ID',
    username VARCHAR(50) NULL COMMENT '账号',
    action VARCHAR(50) NOT NULL COMMENT '操作类型',
    target_id BIGINT NULL COMMENT '操作对象ID',
    detail VARCHAR(500) NULL COMMENT '操作详情',
    ip VARCHAR(64) NULL COMMENT '客户端IP',
    user_agent VARCHAR(500) NULL COMMENT '客户端User-Agent',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_operation_log_user_id (user_id),
    KEY idx_operation_log_action (action),
    KEY idx_operation_log_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';

INSERT INTO sys_user (id, username, password_salt, password_hash, nickname, status)
SELECT 1, 'admin', 'LessonMind2026', '16b1b54c4bd5593ea01cecd8822bdf2ebf1012d22cdf0587abe766f288643cba', '系统管理员', 'ENABLED'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'admin');

CREATE TABLE IF NOT EXISTS lesson_file (
    id BIGINT NOT NULL PRIMARY KEY COMMENT '主键ID',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    stored_name VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_type VARCHAR(20) NOT NULL COMMENT '文件类型',
    file_size BIGINT NOT NULL COMMENT '文件大小，单位字节',
    uploader VARCHAR(100) NOT NULL COMMENT '上传人',
    upload_time DATETIME NOT NULL COMMENT '上传时间',
    status VARCHAR(20) NOT NULL COMMENT '文件状态',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_lesson_file_stored_name (stored_name),
    KEY idx_lesson_file_upload_time (upload_time),
    KEY idx_lesson_file_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='教案文件表';

CREATE TABLE IF NOT EXISTS lesson_parse_result (
    id BIGINT NOT NULL PRIMARY KEY COMMENT '主键ID',
    file_id BIGINT NOT NULL COMMENT '文件ID',
    title VARCHAR(255) NULL COMMENT '标题',
    grade VARCHAR(50) NULL COMMENT '年级',
    subject VARCHAR(50) NULL COMMENT '学科',
    objectives JSON NULL COMMENT '教学目标JSON',
    keywords JSON NULL COMMENT '关键词JSON',
    summary VARCHAR(500) NULL COMMENT '摘要',
    duration_ms BIGINT NULL COMMENT '解析耗时，单位毫秒',
    model_name VARCHAR(100) NULL COMMENT '模型名称',
    is_mock TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否mock解析',
    status VARCHAR(20) NOT NULL COMMENT '解析状态',
    failure_reason VARCHAR(500) NULL COMMENT '失败原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_lesson_parse_result_file_id (file_id),
    KEY idx_lesson_parse_result_status (status),
    CONSTRAINT fk_lesson_parse_result_file_id FOREIGN KEY (file_id) REFERENCES lesson_file (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='教案AI解析结果表';
