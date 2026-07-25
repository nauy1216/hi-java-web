package com.example.minispringmvcexample.model;

/**
 * 统一 API 响应对象。
 *
 * <p>真实 RESTful API 通常会统一响应结构，方便前端或调用方处理。
 * mini-spring-mvc 当前会把普通 Java 对象序列化成 JSON，所以这里可以直接返回对象。</p>
 *
 * @param <T> data 字段的数据类型
 */
// 通用响应包装类，T 表示 data 字段里真实业务数据的类型。
public class ApiResponse<T> {
    // 表示本次接口调用在业务层是否成功。
    private final boolean success;
    // 给调用方看的说明文字，成功时通常是 ok，失败时是错误原因。
    private final String message;
    // 真正返回给调用方的业务数据，可以是对象、列表，也可以是 null。
    private final T data;

    /**
     * 创建 API 响应。
     *
     * @param success 是否成功
     * @param message 响应说明
     * @param data 响应数据
     */
    // 私有构造器，限制外部统一通过 ok/error 工厂方法创建响应。
    private ApiResponse(boolean success, String message, T data) {
        // 保存成功标记。
        this.success = success;
        // 保存响应说明。
        this.message = message;
        // 保存业务数据。
        this.data = data;
    }

    /**
     * 创建成功响应。
     *
     * @param data 响应数据
     * @return 成功响应
     * @param <T> 数据类型
     */
    // 创建成功响应，泛型 T 由传入的 data 自动推断。
    public static <T> ApiResponse<T> ok(T data) {
        // success 固定为 true，message 固定为 ok，data 使用调用方传入的数据。
        return new ApiResponse<>(true, "ok", data);
    }

    /**
     * 创建失败响应。
     *
     * @param message 错误说明
     * @return 失败响应
     */
    // 创建失败响应，失败时通常没有业务 data。
    public static ApiResponse<Object> error(String message) {
        // success 固定为 false，message 使用错误原因，data 置空。
        return new ApiResponse<>(false, message, null);
    }
}
