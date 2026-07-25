package com.example.minispringmvc.response;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * 基于 Jackson 的 JSON 序列化器。
 *
 * <p>mini-spring-mvc 之前使用教学版手写 JSON 序列化器。现在改为使用真实开源库 Jackson，
 * 这样示例项目可以更接近标准 Spring MVC 项目的技术栈。</p>
 */
public class JacksonJsonSerializer {
    private final ObjectMapper objectMapper;

    /**
     * 创建 JSON 序列化器。
     */
    public JacksonJsonSerializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        this.objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    /**
     * 把对象序列化成 JSON 字符串。
     *
     * @param value 对象值
     * @return JSON 字符串
     */
    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to write JSON", ex);
        }
    }
}
