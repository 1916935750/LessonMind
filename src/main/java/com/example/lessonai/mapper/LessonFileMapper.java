package com.example.lessonai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lessonai.entity.LessonFile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
/**
 * 教案文件 Mapper。
 *
 * <p>继承 BaseMapper 后可直接使用增删改查和分页查询能力，无需编写 XML。</p>
 */
public interface LessonFileMapper extends BaseMapper<LessonFile> {
}
