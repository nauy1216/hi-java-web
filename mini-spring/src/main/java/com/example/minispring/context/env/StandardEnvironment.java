package com.example.minispring.context.env;

import com.example.minispring.beans.BeansException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 标准配置环境。
 *
 * <p>mini-spring 当前支持三种配置来源，优先级从高到低是：</p>
 *
 * <ol>
 *   <li>JVM 系统属性，例如 {@code -Dserver.port=9090}</li>
 *   <li>操作系统环境变量，例如 {@code SERVER_PORT=9090}</li>
 *   <li>classpath 下的 {@code application.properties}</li>
 * </ol>
 */
public final class StandardEnvironment implements Environment {
    private final Properties properties = new Properties();
    private final ConversionService conversionService;

    /**
     * 创建标准 Environment。
     *
     * @param propertiesFile classpath 下的配置文件名
     * @param conversionService 类型转换服务
     */
    public StandardEnvironment(String propertiesFile, ConversionService conversionService) {
        this.conversionService = conversionService;
        loadProperties(propertiesFile);
    }

    /**
     * 获取字符串配置。
     *
     * @param key 配置 key
     * @return 配置值，不存在返回 null
     */
    @Override
    public String getProperty(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null) {
            return systemValue;
        }

        String environmentValue = System.getenv(toEnvironmentVariableName(key));
        if (environmentValue != null) {
            return environmentValue;
        }

        return properties.getProperty(key);
    }

    /**
     * 获取字符串配置，找不到时返回默认值。
     *
     * @param key 配置 key
     * @param defaultValue 默认值
     * @return 配置值
     */
    @Override
    public String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value == null ? defaultValue : value;
    }

    /**
     * 获取配置并转换成目标类型。
     *
     * @param key 配置 key
     * @param targetType 目标类型
     * @return 转换后的配置值，不存在返回 null
     * @param <T> 目标泛型类型
     */
    @Override
    public <T> T getProperty(String key, Class<T> targetType) {
        String value = getProperty(key);
        if (value == null) {
            return null;
        }
        return conversionService.convert(value, targetType);
    }

    /**
     * 获取配置并转换成目标类型，找不到时返回默认值。
     *
     * @param key 配置 key
     * @param targetType 目标类型
     * @param defaultValue 默认值
     * @return 转换后的配置值
     * @param <T> 目标泛型类型
     */
    @Override
    public <T> T getProperty(String key, Class<T> targetType, T defaultValue) {
        T value = getProperty(key, targetType);
        return value == null ? defaultValue : value;
    }

    /**
     * 解析 {@code @Value} 占位符。
     *
     * @param expression 占位符表达式
     * @param targetType 目标类型
     * @return 转换后的配置值
     */
    @Override
    public Object resolveRequiredPlaceholder(String expression, Class<?> targetType) {
        Placeholder placeholder = parsePlaceholder(expression);
        String value = getProperty(placeholder.key);
        if (value == null) {
            value = placeholder.defaultValue;
        }
        if (value == null) {
            throw new BeansException("No property found for key " + placeholder.key);
        }
        return conversionService.convert(value, targetType);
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
     * 解析占位符表达式。
     *
     * @param expression 表达式
     * @return 占位符信息
     */
    private Placeholder parsePlaceholder(String expression) {
        if (!expression.startsWith("${") || !expression.endsWith("}")) {
            throw new BeansException("Unsupported @Value expression: " + expression);
        }

        String content = expression.substring(2, expression.length() - 1);
        int defaultSeparator = content.indexOf(':');
        if (defaultSeparator < 0) {
            return new Placeholder(content, null);
        }
        String key = content.substring(0, defaultSeparator);
        String defaultValue = content.substring(defaultSeparator + 1);
        return new Placeholder(key, defaultValue);
    }

    /**
     * 把点分隔配置名转成常见环境变量名。
     *
     * <p>例如 {@code server.port} 会尝试读取 {@code SERVER_PORT}。</p>
     *
     * @param key 配置 key
     * @return 环境变量名
     */
    private String toEnvironmentVariableName(String key) {
        return key.replace('.', '_').replace('-', '_').toUpperCase();
    }

    /**
     * 占位符解析结果。
     */
    private static final class Placeholder {
        private final String key;
        private final String defaultValue;

        private Placeholder(String key, String defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }
    }
}
