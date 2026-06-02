package com.example.lessonai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lessonai.entity.LessonParseResult;
import org.apache.ibatis.annotations.Mapper;

@Mapper
/**
 * 教案解析结果 Mapper。
 */
public interface LessonParseResultMapper extends BaseMapper<LessonParseResult> {
}
