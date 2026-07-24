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
    private final List<Filter> filters;
    private final Servlet servlet;
    private int position;

    /**
     * 创建请求过滤器链。
     *
     * @param filters 当前请求要经过的 Filter 列表
     * @param servlet 最终处理请求的 Servlet
     */
    public ApplicationFilterChain(List<Filter> filters, Servlet servlet) {
        this.filters = filters;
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
        if (position < filters.size()) {
            Filter next = filters.get(position);
            position++;
            next.doFilter(request, response, this);
            return;
        }

        servlet.service(request, response);
    }
}
