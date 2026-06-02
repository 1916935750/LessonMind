package com.example.lessonai.config;

import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/**
 * Jackson 序列化配置。
 *
 * <p>MyBatis-Plus 默认使用雪花算法生成 Long 类型 ID，长度通常超过 JavaScript 的安全整数范围。
 * 如果直接以 JSON number 返回，前端会发生精度丢失，导致根据 ID 查询详情或解析时出现“文件不存在”。
 * 因此这里统一把 Long/long 序列化为字符串。</p>
 */
public class JacksonConfig {

    /**
     * 将所有 Long 类型字段输出为 JSON string。
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer longToStringCustomizer() {
        return builder -> builder
                .serializerByType(Long.class, ToStringSerializer.instance)
                .serializerByType(Long.TYPE, ToStringSerializer.instance);
    }
}
