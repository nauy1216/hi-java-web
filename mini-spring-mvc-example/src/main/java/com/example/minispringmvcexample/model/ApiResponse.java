package com.example.minispringmvcexample.model;

/**
 * 统一 API 响应对象。
 *
 * <p>真实 RESTful API 通常会统一响应结构，方便前端或调用方处理。
 * mini-spring-mvc 当前会把普通 Java 对象序列化成 JSON，所以这里可以直接返回对象。</p>
 *
 * @param <T> data 字段的数据类型
 */
public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;

    /**
     * 创建 API 响应。
     *
     * @param success 是否成功
     * @param message 响应说明
     * @param data 响应数据
     */
    private ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /**
     * 创建成功响应。
     *
     * @param data 响应数据
     * @return 成功响应
     * @param <T> 数据类型
     */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "ok", data);
    }

    /**
     * 创建失败响应。
     *
     * @param message 错误说明
     * @return 失败响应
     */
    public static ApiResponse<Object> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
