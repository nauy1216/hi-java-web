package com.example.minitomcat.filter;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.servlet.Servlet;

import java.util.List;

/**
 * 一次请求对应的一条 FilterChain。
 *
 * <p>这个对象保存当前执行到第几个 Filter。每个 Filter 调用
 * {@link #doFilter(HttpRequest, HttpResponse)} 时，链条就向后推进一步。
 * 当所有 Filter 都执行完后，才会调用最终 Servlet。</p>
 */
public final class ApplicationFilterChain implements FilterChain {
    // 当前请求要执行的 Filter 列表。
    private final List<Filter> filters;
    // 所有 Filter 执行完后最终调用的 Servlet。
    private final Servlet servlet;
    // 当前链条已经执行到的位置。
    private int position;

    /**
     * 创建请求过滤器链。
     *
     * @param filters 当前请求要经过的 Filter 列表
     * @param servlet 最终处理请求的 Servlet
     */
    public ApplicationFilterChain(List<Filter> filters, Servlet servlet) {
        // 保存 Filter 列表。
        this.filters = filters;
        // 保存最终 Servlet。
        this.servlet = servlet;
    }

    /**
     * 执行下一个 Filter；如果没有下一个 Filter，则调用 Servlet。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    public void doFilter(HttpRequest request, HttpResponse response) throws Exception {
        // 如果还有未执行的 Filter，就先执行下一个 Filter。
        if (position < filters.size()) {
            // 取出当前位置的 Filter。
            Filter next = filters.get(position);
            // 位置后移，确保下次 doFilter 会进入下一个 Filter。
            position++;
            // 调用 Filter，并把当前链条传进去。
            next.doFilter(request, response, this);
            // 当前 Filter 返回后，本轮链条处理结束。
            return;
        }

        // 所有 Filter 都执行完后，调用最终 Servlet。
        servlet.service(request, response);
    }
}
