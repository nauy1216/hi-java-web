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
        // 先用非泛型方法完成实际转换。
        Object converted = convertValue(value, targetType);
        // 再把 Object 转成调用方声明的目标类型。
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
        // 目标类型本身就是 String 时不需要转换。
        if (targetType == String.class) {
            // 原样返回字符串。
            return value;
        }
        // 支持 int 基本类型和 Integer 包装类型。
        if (targetType == int.class || targetType == Integer.class) {
            // 使用 JDK 标准方法把字符串解析成整数。
            return Integer.parseInt(value);
        }
        // 支持 long 基本类型和 Long 包装类型。
        if (targetType == long.class || targetType == Long.class) {
            // 使用 JDK 标准方法把字符串解析成长整数。
            return Long.parseLong(value);
        }
        // 支持 boolean 基本类型和 Boolean 包装类型。
        if (targetType == boolean.class || targetType == Boolean.class) {
            // 使用 JDK 标准方法把字符串解析成布尔值。
            return Boolean.parseBoolean(value);
        }
        // 支持 double 基本类型和 Double 包装类型。
        if (targetType == double.class || targetType == Double.class) {
            // 使用 JDK 标准方法把字符串解析成浮点数。
            return Double.parseDouble(value);
        }
        // 枚举类型可以通过枚举常量名称转换。
        if (targetType.isEnum()) {
            // asSubclass 用来把 Class<?> 安全转换成 Enum 子类型。
            return Enum.valueOf((Class<? extends Enum>) targetType.asSubclass(Enum.class), value);
        }
        // 当前教学版没有注册更多转换器，不支持的类型直接抛错。
        throw new BeansException("Unsupported conversion target type: " + targetType.getName());
    }
}
