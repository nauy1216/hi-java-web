package com.example.minispringmvc.handler;

import com.example.minispringmvc.annotation.RequestMethod;

import java.util.Objects;

/**
 * 请求映射表的 Key。
 *
 * <p>一次请求是否命中某个 Controller 方法，至少需要两个条件：</p>
 *
 * <ol>
 *   <li>请求方法相同，例如都是 GET</li>
 *   <li>请求路径相同，例如都是 /hello</li>
 * </ol>
 */
final class HandlerKey {
    // 保存 HTTP 请求方法，例如 GET 或 POST。
    private final RequestMethod requestMethod;
    // 保存标准化后的请求路径，例如 /students。
    private final String path;

    /**
     * 创建请求映射 Key。
     *
     * @param requestMethod HTTP 请求方法
     * @param path 请求路径
     */
    HandlerKey(RequestMethod requestMethod, String path) {
        // 记录请求方法，后续 equals 会把它作为唯一性的一部分。
        this.requestMethod = requestMethod;
        // 记录请求路径，后续 equals 会把它作为唯一性的一部分。
        this.path = path;
    }

    /**
     * 获取 HTTP 请求方法。
     *
     * @return HTTP 请求方法
     */
    RequestMethod getRequestMethod() {
        // 返回当前 Key 保存的请求方法。
        return requestMethod;
    }

    /**
     * 获取请求路径。
     *
     * @return 请求路径
     */
    String getPath() {
        // 返回当前 Key 保存的请求路径。
        return path;
    }

    /**
     * 判断两个 Key 是否代表同一个映射。
     *
     * @param other 另一个对象
     * @return 相同返回 true
     */
    @Override
    public boolean equals(Object other) {
        // 如果两个引用指向同一个对象，它们一定相等。
        if (this == other) {
            // 直接返回 true，避免后续多余判断。
            return true;
        }
        // 如果另一个对象不是 HandlerKey 类型，就不可能表示同一个映射。
        if (!(other instanceof HandlerKey)) {
            // 类型不同直接返回 false。
            return false;
        }
        // 强制转换后才能读取另一个 Key 的字段。
        HandlerKey that = (HandlerKey) other;
        // 请求方法和路径都相同，才认为是同一条请求映射。
        return requestMethod == that.requestMethod && Objects.equals(path, that.path);
    }

    /**
     * 计算哈希值，供 Map 使用。
     *
     * @return 哈希值
     */
    @Override
    public int hashCode() {
        // 使用请求方法和路径一起计算哈希，保证与 equals 的判断字段一致。
        return Objects.hash(requestMethod, path);
    }

    /**
     * 返回适合日志和异常信息阅读的文本。
     *
     * @return Key 文本
     */
    @Override
    public String toString() {
        // 拼成类似 GET /students 的文本，方便日志和异常信息阅读。
        return requestMethod + " " + path;
    }
}
