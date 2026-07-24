package com.example.minispring.context.env;

import com.example.minispring.beans.BeansException;

/**
 * 默认类型转换服务。
 *
 * <p>mini-spring 当前先支持最常见的配置类型：</p>
 *
 * <ol>
 *   <li>{@code String}</li>
 *   <li>{@code int / Integer}</li>
 *   <li>{@code long / Long}</li>
 *   <li>{@code boolean / Boolean}</li>
 *   <li>{@code double / Double}</li>
 *   <li>{@code enum}</li>
 * </ol>
 */
public final class DefaultConversionService implements ConversionService {
    /**
     * 把字符串转换成目标类型。
     *
     * @param value 字符串值
     * @param targetType 目标类型
     * @return 转换后的对象
     * @param <T> 目标泛型类型
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T convert(String value, Class<T> targetType) {
        Object converted = convertValue(value, targetType);
        return (T) converted;
    }

    /**
     * 执行具体转换。
     *
     * @param value 字符串值
     * @param targetType 目标类型
     * @return 转换后的对象
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object convertValue(String value, Class<?> targetType) {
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
        if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(value);
        }
        if (targetType.isEnum()) {
            return Enum.valueOf((Class<? extends Enum>) targetType.asSubclass(Enum.class), value);
        }
        throw new BeansException("Unsupported conversion target type: " + targetType.getName());
    }
}
