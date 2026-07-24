package com.example.tomcatexample.util;

/**
 * 极简 JSON 工具。
 *
 * <p>为了保持“原生 Servlet + JDBC”的学习体验，这里不引入 Jackson/Gson，
 * 只手写当前接口需要的字符串转义。</p>
 */
public final class JsonUtil {
    /**
     * 工具类不需要实例化。
     */
    private JsonUtil() {
    }

    /**
     * 把字符串包装为 JSON 字符串字面量。
     *
     * @param value 原始字符串
     * @return JSON 字符串；如果 value 为 null，返回 JSON null
     */
    public static String quote(String value) {
        if (value == null) {
            return "null";
        }

        StringBuilder json = new StringBuilder();
        json.append('"');
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"':
                    json.append("\\\"");
                    break;
                case '\\':
                    json.append("\\\\");
                    break;
                case '\n':
                    json.append("\\n");
                    break;
                case '\r':
                    json.append("\\r");
                    break;
                case '\t':
                    json.append("\\t");
                    break;
                default:
                    json.append(ch);
                    break;
            }
        }
        json.append('"');
        return json.toString();
    }

    /**
     * 生成简单错误 JSON。
     *
     * @param message 错误信息
     * @return JSON 对象字符串
     */
    public static String error(String message) {
        return "{\"error\":" + quote(message) + "}";
    }
}
