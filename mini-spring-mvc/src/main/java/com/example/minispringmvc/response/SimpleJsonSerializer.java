package com.example.minispringmvc.response;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 极简 JSON 序列化器。
 *
 * <p>它只服务于 mini-spring-mvc 教学项目，目标是让新手看懂“对象如何被写成 JSON”。
 * 因此它刻意不追求完整 JSON 序列化框架的能力，例如循环引用、日期格式、泛型类型、
 * 字段命名策略等都不处理。</p>
 */
public class SimpleJsonSerializer {
    /**
     * 把对象转换成 JSON 字符串。
     *
     * @param value 要序列化的值
     * @return JSON 字符串
     */
    public String toJson(Object value) {
        StringBuilder builder = new StringBuilder();
        writeValue(value, builder);
        return builder.toString();
    }

    /**
     * 写任意类型的 JSON 值。
     *
     * @param value 当前值
     * @param builder 输出缓冲区
     */
    private void writeValue(Object value, StringBuilder builder) {
        if (value == null) {
            builder.append("null");
            return;
        }
        if (value instanceof String || value instanceof Character || value.getClass().isEnum()) {
            writeString(String.valueOf(value), builder);
            return;
        }
        if (value instanceof Number || value instanceof Boolean) {
            builder.append(value);
            return;
        }
        if (value instanceof Map) {
            writeMap((Map<?, ?>) value, builder);
            return;
        }
        if (value instanceof Iterable) {
            writeIterable((Iterable<?>) value, builder);
            return;
        }
        if (value.getClass().isArray()) {
            writeArray(value, builder);
            return;
        }
        writeObject(value, builder);
    }

    /**
     * 写 JSON 字符串，并处理必要的转义。
     *
     * @param value 字符串值
     * @param builder 输出缓冲区
     */
    private void writeString(String value, StringBuilder builder) {
        builder.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '"' || ch == '\\') {
                builder.append('\\').append(ch);
            } else if (ch == '\n') {
                builder.append("\\n");
            } else if (ch == '\r') {
                builder.append("\\r");
            } else if (ch == '\t') {
                builder.append("\\t");
            } else {
                builder.append(ch);
            }
        }
        builder.append('"');
    }

    /**
     * 写 Map。
     *
     * @param map Map 值
     * @param builder 输出缓冲区
     */
    private void writeMap(Map<?, ?> map, StringBuilder builder) {
        builder.append('{');
        Iterator<? extends Map.Entry<?, ?>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<?, ?> entry = iterator.next();
            writeString(String.valueOf(entry.getKey()), builder);
            builder.append(':');
            writeValue(entry.getValue(), builder);
            if (iterator.hasNext()) {
                builder.append(',');
            }
        }
        builder.append('}');
    }

    /**
     * 写 Iterable。
     *
     * @param values 集合值
     * @param builder 输出缓冲区
     */
    private void writeIterable(Iterable<?> values, StringBuilder builder) {
        builder.append('[');
        Iterator<?> iterator = values.iterator();
        while (iterator.hasNext()) {
            writeValue(iterator.next(), builder);
            if (iterator.hasNext()) {
                builder.append(',');
            }
        }
        builder.append(']');
    }

    /**
     * 写数组。
     *
     * @param array 数组对象
     * @param builder 输出缓冲区
     */
    private void writeArray(Object array, StringBuilder builder) {
        builder.append('[');
        int length = Array.getLength(array);
        for (int i = 0; i < length; i++) {
            writeValue(Array.get(array, i), builder);
            if (i < length - 1) {
                builder.append(',');
            }
        }
        builder.append(']');
    }

    /**
     * 写普通 Java 对象。
     *
     * @param value 对象
     * @param builder 输出缓冲区
     */
    private void writeObject(Object value, StringBuilder builder) {
        builder.append('{');
        List<Field> fields = serializableFields(value.getClass());
        for (int i = 0; i < fields.size(); i++) {
            Field field = fields.get(i);
            writeString(field.getName(), builder);
            builder.append(':');
            writeValue(readField(value, field), builder);
            if (i < fields.size() - 1) {
                builder.append(',');
            }
        }
        builder.append('}');
    }

    /**
     * 获取可以序列化的字段。
     *
     * @param type 对象类型
     * @return 字段列表
     */
    private List<Field> serializableFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isTransient(modifiers)) {
                    continue;
                }
                field.setAccessible(true);
                fields.add(field);
            }
            current = current.getSuperclass();
        }
        return fields;
    }

    /**
     * 读取字段值。
     *
     * @param target 对象
     * @param field 字段
     * @return 字段值
     */
    private Object readField(Object target, Field field) {
        try {
            return field.get(target);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException("Failed to read field " + field.getName()
                    + " on " + target.getClass().getName(), ex);
        }
    }
}
