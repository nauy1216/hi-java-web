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
    private final RequestMethod requestMethod;
    private final String path;

    /**
     * 创建请求映射 Key。
     *
     * @param requestMethod HTTP 请求方法
     * @param path 请求路径
     */
    HandlerKey(RequestMethod requestMethod, String path) {
        this.requestMethod = requestMethod;
        this.path = path;
    }

    /**
     * 获取 HTTP 请求方法。
     *
     * @return HTTP 请求方法
     */
    RequestMethod getRequestMethod() {
        return requestMethod;
    }

    /**
     * 获取请求路径。
     *
     * @return 请求路径
     */
    String getPath() {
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
        if (this == other) {
            return true;
        }
        if (!(other instanceof HandlerKey)) {
            return false;
        }
        HandlerKey that = (HandlerKey) other;
        return requestMethod == that.requestMethod && Objects.equals(path, that.path);
    }

    /**
     * 计算哈希值，供 Map 使用。
     *
     * @return 哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(requestMethod, path);
    }

    /**
     * 返回适合日志和异常信息阅读的文本。
     *
     * @return Key 文本
     */
    @Override
    public String toString() {
        return requestMethod + " " + path;
    }
}
