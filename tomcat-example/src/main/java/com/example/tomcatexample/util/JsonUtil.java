package com.example.tomcatexample.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JSON 工具。
 *
 * <p>当前项目使用 Jackson 处理 JSON 字符串转义，避免继续维护手写转义规则。</p>
 */
public final class JsonUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 工具类不需要实例化。
     */
    private JsonUtil() {
    }

    /**
     * 把字符串包装为 JSON 字符串字面量。
     *
     * @param value 原始字符串
     * @return JSON 字符串；如果 value 为 null，返回 JSON null
     */
    public static String quote(String value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to write JSON string", ex);
        }
    }

    /**
     * 生成简单错误 JSON。
     *
     * @param message 错误信息
     * @return JSON 对象字符串
     */
    public static String error(String message) {
        return "{\"error\":" + quote(message) + "}";
    }
}
