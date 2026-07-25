package com.example.minitomcat.webapp.filter;

import com.example.minitomcat.filter.Filter;
import com.example.minitomcat.filter.FilterChain;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 示例日志 Filter。
 *
 * <p>它在请求进入 Servlet 前后打印日志，用来观察 FilterChain 的执行顺序。</p>
 */
public final class LoggingFilter implements Filter {
    // 日志对象，用于打印 Filter 执行前后信息。
    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    /**
     * 打印请求方法、路径和耗时。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param chain 过滤器链
     */
    @Override
    public void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
        // 记录开始时间，用来计算整个后续链路耗时。
        long startNanos = System.nanoTime();
        // finally 确保即使后续 Servlet 抛异常，也能打印 after 日志。
        try {
            // 打印请求进入 FilterChain 的日志。
            log.info("[Filter] before {} {}", request.getMethod(), request.getPath());
            // 继续执行下一个 Filter 或 Servlet。
            chain.doFilter(request, response);
        } finally {
            // 计算耗时，单位微秒。
            long elapsedMicros = (System.nanoTime() - startNanos) / 1_000;
            // 打印请求离开 FilterChain 的日志。
            log.info("[Filter] after {} {}, cost={}us", request.getMethod(), request.getPath(), elapsedMicros);
        }
    }
}
