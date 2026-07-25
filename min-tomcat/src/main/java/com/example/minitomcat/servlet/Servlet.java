package com.example.minitomcat.servlet;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;

/**
 * 简化版 Servlet 接口。
 *
 * <p>真实 Servlet API 来自 Jakarta/Java EE。这里为了学习 Servlet 的核心思想，
 * 定义一个最小接口，只保留生命周期和处理请求的核心方法。</p>
 */
public interface Servlet {
    /**
     * Servlet 初始化钩子。
     *
     * <p>真实项目中可以在这里加载配置、建立连接、准备缓存等。</p>
     *
     * @throws Exception 初始化失败时抛出
     */
    default void init() throws Exception {
        // 默认没有初始化逻辑，业务 Servlet 可以按需覆盖。
    }

    /**
     * 处理一次 HTTP 请求。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 业务处理失败时抛出
     */
    // 处理一次 HTTP 请求。
    void service(HttpRequest request, HttpResponse response) throws Exception;

    /**
     * Servlet 销毁钩子。
     *
     * <p>服务器停止时调用，可用于释放资源。</p>
     *
     * @throws Exception 资源释放失败时抛出
     */
    default void destroy() throws Exception {
        // 默认没有销毁逻辑，业务 Servlet 可以按需覆盖。
    }
}
