package com.example.minitomcat.filter;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;

/**
 * 简化版 FilterChain。
 *
 * <p>Filter 通过它把请求继续交给链上的下一个 Filter 或最终 Servlet。</p>
 */
public interface FilterChain {
    /**
     * 执行过滤器链的下一步。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 过滤器或 Servlet 处理失败时抛出
     */
    // 推进过滤器链到下一步。
    void doFilter(HttpRequest request, HttpResponse response) throws Exception;
}
