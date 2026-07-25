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
    // 保存从 application.properties 加载出来的配置。
    private final Properties properties = new Properties();
    // 保存类型转换服务，用于把字符串配置转换成目标字段类型。
    private final ConversionService conversionService;

    /**
     * 创建标准 Environment。
     *
     * @param propertiesFile classpath 下的配置文件名
     * @param conversionService 类型转换服务
     */
    public StandardEnvironment(String propertiesFile, ConversionService conversionService) {
        // 保存外部传入的类型转换服务。
        this.conversionService = conversionService;
        // 启动时立即加载 classpath 下的配置文件。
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
        // 第一优先级：读取 JVM 系统属性。
        String systemValue = System.getProperty(key);
        // 如果系统属性存在，就直接返回。
        if (systemValue != null) {
            // 返回系统属性值。
            return systemValue;
        }

        // 第二优先级：读取操作系统环境变量。
        String environmentValue = System.getenv(toEnvironmentVariableName(key));
        // 如果环境变量存在，就直接返回。
        if (environmentValue != null) {
            // 返回环境变量值。
            return environmentValue;
        }

        // 第三优先级：读取 application.properties。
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
        // 先尝试按普通规则读取配置。
        String value = getProperty(key);
        // 找不到配置时返回调用方传入的默认值。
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
        // 先读取字符串形式的配置。
        String value = getProperty(key);
        // 配置不存在时返回 null。
        if (value == null) {
            // 没有值，不执行类型转换。
            return null;
        }
        // 使用 ConversionService 转成目标类型。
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
        // 先读取并转换配置。
        T value = getProperty(key, targetType);
        // 配置不存在时返回调用方给定的默认值。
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
        // 解析 ${key} 或 ${key:defaultValue} 表达式。
        Placeholder placeholder = parsePlaceholder(expression);
        // 按配置优先级读取 key 对应的值。
        String value = getProperty(placeholder.key);
        // 如果配置不存在，尝试使用占位符中的默认值。
        if (value == null) {
            // 使用 ${key:defaultValue} 中的 defaultValue。
            value = placeholder.defaultValue;
        }
        // 如果配置和默认值都不存在，说明必填配置缺失。
        if (value == null) {
            // 抛出异常，提示缺少哪个配置 key。
            throw new BeansException("No property found for key " + placeholder.key);
        }
        // 把字符串配置转换成字段或参数需要的目标类型。
        return conversionService.convert(value, targetType);
    }

    /**
     * 加载 properties 文件。
     *
     * @param propertiesFile classpath 下的配置文件名
     */
    private void loadProperties(String propertiesFile) {
        // 使用当前线程上下文 ClassLoader 读取 classpath 资源。
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        // try-with-resources 确保输入流使用后自动关闭。
        try (InputStream input = classLoader.getResourceAsStream(propertiesFile)) {
            // 配置文件不存在时不报错，表示只使用系统属性和环境变量。
            if (input == null) {
                // 直接返回。
                return;
            }
            // 用 UTF-8 读取 properties 文件。
            properties.load(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException ex) {
            // 文件读取失败时包装为 BeansException。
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
        // 当前只支持 ${...} 格式的 @Value 表达式。
        if (!expression.startsWith("${") || !expression.endsWith("}")) {
            // 格式不支持时直接抛出异常。
            throw new BeansException("Unsupported @Value expression: " + expression);
        }

        // 去掉开头的 ${ 和结尾的 }，得到内部内容。
        String content = expression.substring(2, expression.length() - 1);
        // 查找默认值分隔符 :。
        int defaultSeparator = content.indexOf(':');
        // 没有冒号时，整个内容都是配置 key。
        if (defaultSeparator < 0) {
            // 返回只有 key、没有默认值的占位符。
            return new Placeholder(content, null);
        }
        // 冒号前面是配置 key。
        String key = content.substring(0, defaultSeparator);
        // 冒号后面是默认值。
        String defaultValue = content.substring(defaultSeparator + 1);
        // 返回带默认值的占位符。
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
        // 环境变量通常用大写和下划线，所以把点和横线都转成下划线。
        return key.replace('.', '_').replace('-', '_').toUpperCase();
    }

    /**
     * 占位符解析结果。
     */
    private static final class Placeholder {
        // 保存配置 key。
        private final String key;
        // 保存默认值，没有默认值时为 null。
        private final String defaultValue;

        // 创建占位符解析结果。
        private Placeholder(String key, String defaultValue) {
            // 记录配置 key。
            this.key = key;
            // 记录默认值。
            this.defaultValue = defaultValue;
        }
    }
}
