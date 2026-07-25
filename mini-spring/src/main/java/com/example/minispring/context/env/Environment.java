package com.example.minispring.context.env;

/**
 * 配置环境接口。
 *
 * <p>Environment 负责统一读取配置。使用者不需要关心配置来自 properties 文件、
 * JVM 系统属性还是操作系统环境变量。</p>
 */
public interface Environment {
    /**
     * 按 key 获取字符串配置。
     *
     * @param key 配置 key
     * @return 配置值，不存在返回 null
     */
    // 根据 key 获取字符串配置，找不到返回 null。
    String getProperty(String key);

    /**
     * 按 key 获取字符串配置，找不到时返回默认值。
     *
     * @param key 配置 key
     * @param defaultValue 默认值
     * @return 配置值
     */
    // 根据 key 获取字符串配置，找不到返回 defaultValue。
    String getProperty(String key, String defaultValue);

    /**
     * 按 key 获取配置，并转换成目标类型。
     *
     * @param key 配置 key
     * @param targetType 目标类型
     * @return 转换后的配置值，不存在返回 null
     * @param <T> 目标泛型类型
     */
    // 根据 key 获取配置，并转换成 targetType 类型。
    <T> T getProperty(String key, Class<T> targetType);

    /**
     * 按 key 获取配置，并转换成目标类型；找不到时返回默认值。
     *
     * @param key 配置 key
     * @param targetType 目标类型
     * @param defaultValue 默认值
     * @return 转换后的配置值
     * @param <T> 目标泛型类型
     */
    // 根据 key 获取并转换配置，找不到返回 defaultValue。
    <T> T getProperty(String key, Class<T> targetType, T defaultValue);

    /**
     * 解析 {@code @Value} 占位符表达式。
     *
     * <p>支持 {@code ${key}} 和 {@code ${key:defaultValue}} 两种格式。</p>
     *
     * @param expression 占位符表达式
     * @param targetType 目标类型
     * @return 转换后的配置值
     */
    // 解析 @Value 使用的 ${...} 表达式，并转换成目标类型。
    Object resolveRequiredPlaceholder(String expression, Class<?> targetType);
}
