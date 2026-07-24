package com.example.minispring.util;

import com.example.minispring.beans.BeansException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 配置解析器。
 *
 * <p>当前只读取 classpath 下的 {@code application.properties}，并支持
 * {@code ${key}} 格式的占位符。</p>
 */
public final class PropertyResolver {
    private final Properties properties = new Properties();

    /**
     * 创建配置解析器。
     *
     * @param propertiesFile classpath 下的配置文件名
     */
    public PropertyResolver(String propertiesFile) {
        loadProperties(propertiesFile);
    }

    /**
     * 解析配置表达式并转换成目标类型。
     *
     * @param expression 配置表达式，例如 {@code ${app.name}}
     * @param targetType 目标字段类型
     * @return 转换后的值
     */
    public Object resolve(String expression, Class<?> targetType) {
        String key = parsePlaceholder(expression);
        String value = properties.getProperty(key);
        if (value == null) {
            throw new BeansException("No property found for key " + key);
        }
        return convert(value, targetType);
    }

    /**
     * 加载 properties 文件。
     *
     * @param propertiesFile classpath 下的配置文件名
     */
    private void loadProperties(String propertiesFile) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = classLoader.getResourceAsStream(propertiesFile)) {
            if (input == null) {
                return;
            }
            properties.load(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new BeansException("Failed to load " + propertiesFile, ex);
        }
    }

    /**
     * 从 {@code ${key}} 中解析出 key。
     *
     * @param expression 配置表达式
     * @return 配置 key
     */
    private String parsePlaceholder(String expression) {
        if (!expression.startsWith("${") || !expression.endsWith("}")) {
            throw new BeansException("Unsupported @Value expression: " + expression);
        }
        return expression.substring(2, expression.length() - 1);
    }

    /**
     * 把字符串配置转换为字段需要的类型。
     *
     * @param value 字符串值
     * @param targetType 目标类型
     * @return 转换后的值
     */
    private Object convert(String value, Class<?> targetType) {
        if (targetType == String.class) {
            return value;
        }
        if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(value);
        }
        if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(value);
        }
        if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(value);
        }
        throw new BeansException("Unsupported @Value target type: " + targetType.getName());
    }
}
