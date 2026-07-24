package com.example.minitomcat.webapp.filter;

import com.example.minitomcat.filter.Filter;
import com.example.minitomcat.filter.FilterChain;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;

/**
 * 示例日志 Filter。
 *
 * <p>它在请求进入 Servlet 前后打印日志，用来观察 FilterChain 的执行顺序。</p>
 */
public final class LoggingFilter implements Filter {
    /**
     * 打印请求方法、路径和耗时。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param chain 过滤器链
     */
    @Override
    public void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
        long startNanos = System.nanoTime();
        try {
            System.out.println("[Filter] before " + request.getMethod() + " " + request.getPath());
            chain.doFilter(request, response);
        } finally {
            long elapsedMicros = (System.nanoTime() - startNanos) / 1_000;
            System.out.println("[Filter] after " + request.getMethod() + " " + request.getPath()
                    + ", cost=" + elapsedMicros + "us");
        }
    }
}
