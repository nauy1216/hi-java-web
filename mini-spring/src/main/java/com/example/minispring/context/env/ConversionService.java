package com.example.minispring.context.env;

/**
 * 类型转换服务。
 *
 * <p>配置文件、系统属性、环境变量读取出来都是字符串。
 * 但 Java 字段可能是 {@code int}、{@code boolean}、枚举等类型，
 * 所以需要统一的转换入口。</p>
 */
public interface ConversionService {
    /**
     * 把字符串转换成目标类型。
     *
     * @param value 字符串值
     * @param targetType 目标类型
     * @return 转换后的对象
     * @param <T> 目标泛型类型
     */
    // 把字符串 value 转换成 targetType 指定的 Java 类型。
    <T> T convert(String value, Class<T> targetType);
}
