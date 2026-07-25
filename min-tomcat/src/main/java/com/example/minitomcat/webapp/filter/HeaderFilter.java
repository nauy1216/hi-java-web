package com.example.minitomcat.webapp.filter;

import com.example.minitomcat.filter.Filter;
import com.example.minitomcat.filter.FilterChain;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;

/**
 * 示例 Header Filter。
 *
 * <p>它给所有响应添加一个自定义 Header，方便通过 curl 观察 Filter 是否生效。</p>
 */
public final class HeaderFilter implements Filter {
    /**
     * 添加响应 Header，然后继续执行后续 Filter 或 Servlet。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @param chain 过滤器链
     */
    @Override
    public void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
        // 给所有响应添加统一 Header。
        response.setHeader("X-Mini-Tomcat", "filter-enabled");
        // 继续执行下一个 Filter 或最终 Servlet。
        chain.doFilter(request, response);
    }
}
