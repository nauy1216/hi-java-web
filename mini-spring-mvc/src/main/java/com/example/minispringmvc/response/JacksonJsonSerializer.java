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
    // Jackson 的核心对象，负责 Java 对象和 JSON 字符串之间的转换。
    private final ObjectMapper objectMapper;

    /**
     * 创建 JSON 序列化器。
     */
    public JacksonJsonSerializer() {
        // 创建 ObjectMapper 实例。
        this.objectMapper = new ObjectMapper();
        // 允许 Jackson 直接访问字段，这样没有 getter 的学习示例对象也能正常序列化。
        this.objectMapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        // 空对象序列化时不报错，学习项目里可以更宽松地观察输出。
        this.objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
    }

    /**
     * 把对象序列化成 JSON 字符串。
     *
     * @param value 对象值
     * @return JSON 字符串
     */
    public String toJson(Object value) {
        // Jackson 序列化可能失败，所以这里统一捕获后转换为运行时异常。
        try {
            // 把 Java 对象转换成 JSON 字符串。
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            // 序列化失败通常表示返回对象结构不适合转 JSON。
            throw new IllegalStateException("Failed to write JSON", ex);
        }
    }
}
