package com.example.minitomcat.db;

/**
 * 极简 JSON 工具类。
 *
 * <p>项目当前不使用 Jackson/Gson 等第三方库，所以这里只提供必要的字符串转义方法。</p>
 */
public final class JsonUtil {
    /**
     * 工具类不需要创建实例。
     */
    private JsonUtil() {
    }

    /**
     * 把 Java 字符串转换成 JSON 字符串字面量。
     *
     * @param value Java 字符串；可以为 {@code null}
     * @return JSON 字符串；输入为 {@code null} 时返回 {@code null}
     */
    public static String quote(String value) {
        if (value == null) {
            return "null";
        }

        StringBuilder json = new StringBuilder(value.length() + 2);
        json.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            appendEscaped(json, ch);
        }
        json.append('"');
        return json.toString();
    }

    /**
     * 追加一个经过 JSON 转义的字符。
     *
     * @param json 目标 JSON 字符串构造器
     * @param ch 原始字符
     */
    private static void appendEscaped(StringBuilder json, char ch) {
        switch (ch) {
            case '"' -> json.append("\\\"");
            case '\\' -> json.append("\\\\");
            case '\b' -> json.append("\\b");
            case '\f' -> json.append("\\f");
            case '\n' -> json.append("\\n");
            case '\r' -> json.append("\\r");
            case '\t' -> json.append("\\t");
            default -> {
                if (ch < 0x20) {
                    json.append(String.format("\\u%04x", (int) ch));
                } else {
                    json.append(ch);
                }
            }
        }
    }
}
