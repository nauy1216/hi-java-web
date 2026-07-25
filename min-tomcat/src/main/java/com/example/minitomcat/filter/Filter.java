package com.example.minitomcat.filter;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;

/**
 * 简化版 Filter 接口。
 *
 * <p>Filter 位于请求进入 Servlet 之前，可以做日志、鉴权、编码处理、
 * 统一 Header 等横切逻辑。真实 Servlet 规范中的 Filter 也是这个思想。</p>
 */
public interface Filter {
    /**
     * Filter 初始化钩子。
     *
     * @throws Exception 初始化失败时抛出
     */
    default void init() throws Exception {
        // 默认没有初始化逻辑，具体 Filter 可以按需覆盖。
    }

    /**
     * 处理请求，并决定是否继续向后调用 FilterChain。
     *
     * <p>如果调用 {@code chain.doFilter(request, response)}，请求会继续进入下一个
     * Filter 或最终 Servlet；如果不调用，请求会在当前 Filter 截断。</p>
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param chain 当前请求的过滤器链
     * @throws Exception 处理失败时抛出
     */
    // 处理请求，并通过 chain 决定是否继续执行后续 Filter 或 Servlet。
    void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception;

    /**
     * Filter 销毁钩子。
     *
     * @throws Exception 资源释放失败时抛出
     */
    default void destroy() throws Exception {
        // 默认没有销毁逻辑，具体 Filter 可以按需覆盖。
    }
}
