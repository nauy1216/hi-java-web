package com.example.minimybatis.reflection;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.Map;

/**
 * 反射工具类。
 */
public final class ReflectionUtils {
    /**
     * 工具类不需要创建实例。
     */
    private ReflectionUtils() {
    }

    /**
     * 创建对象实例。
     *
     * @param type 类型
     * @return 对象实例
     */
    public static Object createInstance(Class<?> type) {
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to create instance: " + type.getName(), ex);
        }
    }

    /**
     * 从用户传入参数中读取指定属性。
     *
     * @param parameter 用户传入参数
     * @param propertyName 属性名
     * @return 属性值
     */
    public static Object readParameterValue(Object parameter, String propertyName) {
        if (parameter == null) {
            return null;
        }
        if (parameter instanceof Map<?, ?> map) {
            return map.get(propertyName);
        }
        if (isSimpleValue(parameter.getClass())) {
            return parameter;
        }
        return readBeanProperty(parameter, propertyName);
    }

    /**
     * 向对象写入属性。
     *
     * @param target 目标对象
     * @param columnLabel 数据库列名
     * @param value 数据库字段值
     */
    public static void writeProperty(Object target, String columnLabel, Object value) {
        String propertyName = toCamelCase(columnLabel);
        writePropertyByName(target, propertyName, value);
    }

    /**
     * 按 Java 属性名向对象写入属性。
     *
     * @param target 目标对象
     * @param propertyName Java 属性名
     * @param value 数据库字段值
     */
    public static void writePropertyByName(Object target, String propertyName, Object value) {
        Method setter = findSetter(target.getClass(), propertyName);
        if (setter != null) {
            invokeSetter(target, setter, value);
            return;
        }
        Field field = findField(target.getClass(), propertyName);
        if (field != null) {
            writeField(target, field, value);
        }
    }

    /**
     * 读取 JavaBean 属性。
     *
     * @param target 目标对象
     * @param propertyName 属性名
     * @return 属性值
     */
    private static Object readBeanProperty(Object target, String propertyName) {
        Method getter = findGetter(target.getClass(), propertyName);
        if (getter != null) {
            try {
                return getter.invoke(target);
            } catch (Exception ex) {
                throw new IllegalStateException("Failed to read property: " + propertyName, ex);
            }
        }
        Field field = findField(target.getClass(), propertyName);
        if (field != null) {
            try {
                field.setAccessible(true);
                return field.get(target);
            } catch (IllegalAccessException ex) {
                throw new IllegalStateException("Failed to read field: " + propertyName, ex);
            }
        }
        throw new IllegalArgumentException("Parameter property not found: " + propertyName);
    }

    /**
     * 查找 getter 方法。
     *
     * @param type 类型
     * @param propertyName 属性名
     * @return getter 方法
     */
    private static Method findGetter(Class<?> type, String propertyName) {
        String getterName = "get" + capitalize(propertyName);
        try {
            return type.getMethod(getterName);
        } catch (NoSuchMethodException ex) {
            return null;
        }
    }

    /**
     * 查找 setter 方法。
     *
     * @param type 类型
     * @param propertyName 属性名
     * @return setter 方法
     */
    private static Method findSetter(Class<?> type, String propertyName) {
        String setterName = "set" + capitalize(propertyName);
        for (Method method : type.getMethods()) {
            if (method.getName().equals(setterName) && method.getParameterCount() == 1) {
                return method;
            }
        }
        return null;
    }

    /**
     * 查找字段。
     *
     * @param type 类型
     * @param fieldName 字段名
     * @return 字段
     */
    private static Field findField(Class<?> type, String fieldName) {
        Class<?> current = type;
        while (current != null && !Object.class.equals(current)) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    /**
     * 调用 setter 方法。
     *
     * @param target 目标对象
     * @param setter setter 方法
     * @param value 原始值
     */
    private static void invokeSetter(Object target, Method setter, Object value) {
        try {
            setter.invoke(target, convertValue(value, setter.getParameterTypes()[0]));
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to write property by setter: " + setter.getName(), ex);
        }
    }

    /**
     * 写入字段。
     *
     * @param target 目标对象
     * @param field 字段
     * @param value 原始值
     */
    private static void writeField(Object target, Field field, Object value) {
        try {
            field.setAccessible(true);
            field.set(target, convertValue(value, field.getType()));
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException("Failed to write field: " + field.getName(), ex);
        }
    }

    /**
     * 转换数据库值到目标 Java 类型。
     *
     * @param value 原始值
     * @param targetType 目标类型
     * @return 转换后的值
     */
    private static Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }
        if (targetType.isAssignableFrom(value.getClass())) {
            return value;
        }
        if (Long.class.equals(targetType) || long.class.equals(targetType)) {
            return ((Number) value).longValue();
        }
        if (Integer.class.equals(targetType) || int.class.equals(targetType)) {
            return ((Number) value).intValue();
        }
        if (BigDecimal.class.equals(targetType)) {
            return value instanceof BigDecimal ? value : new BigDecimal(value.toString());
        }
        if (String.class.equals(targetType)) {
            return value.toString();
        }
        if (java.time.LocalDate.class.equals(targetType) && value instanceof Date date) {
            return date.toLocalDate();
        }
        if (java.time.LocalDateTime.class.equals(targetType) && value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        return value;
    }

    /**
     * 判断是否为简单值类型。
     *
     * @param type 类型
     * @return 是简单值返回 true
     */
    private static boolean isSimpleValue(Class<?> type) {
        return type.isPrimitive()
                || String.class.equals(type)
                || Number.class.isAssignableFrom(type)
                || Boolean.class.equals(type)
                || Character.class.equals(type)
                || java.util.Date.class.isAssignableFrom(type)
                || java.time.temporal.Temporal.class.isAssignableFrom(type);
    }

    /**
     * 下划线命名转驼峰命名。
     *
     * @param value 原始名称
     * @return 驼峰名称
     */
    private static String toCamelCase(String value) {
        StringBuilder builder = new StringBuilder();
        boolean upperNext = false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '_') {
                upperNext = true;
            } else if (upperNext) {
                builder.append(Character.toUpperCase(ch));
                upperNext = false;
            } else {
                builder.append(ch);
            }
        }
        return builder.toString();
    }

    /**
     * 首字母大写。
     *
     * @param value 原始字符串
     * @return 首字母大写后的字符串
     */
    private static String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
