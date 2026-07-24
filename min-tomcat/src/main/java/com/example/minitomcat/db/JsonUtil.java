package com.example.minitomcat.db;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JSON 工具类。
 *
 * <p>当前项目使用 Jackson 处理 JSON 字符串转义，避免继续维护手写转义规则。</p>
 */
public final class JsonUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 工具类不需要创建实例。
     */
    private JsonUtil() {
    }

    /**
     * 把 Java 字符串转换成 JSON 字符串字面量。
     *
     * @param value Java 字符串；可以为 {@code null}
     * @return JSON 字符串；输入为 {@code null} 时返回 {@code null}
     */
    public static String quote(String value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to write JSON string", ex);
        }
    }
}
