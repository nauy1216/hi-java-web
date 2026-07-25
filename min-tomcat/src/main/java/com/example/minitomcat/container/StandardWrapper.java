package com.example.minitomcat.container;

import com.example.minitomcat.core.LifecycleBase;
import com.example.minitomcat.filter.ApplicationFilterChain;
import com.example.minitomcat.filter.Filter;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.servlet.Servlet;

import java.util.List;

/**
 * 简化版 Wrapper。
 *
 * <p>Wrapper 是容器树最末端的一层，通常一个 Wrapper 对应一个 Servlet。
 * 请求最终会落到这里，然后调用 Servlet.service。</p>
 */
public final class StandardWrapper extends LifecycleBase implements Container {
    // Wrapper 名称，也就是 Servlet 名称。
    private final String name;
    // 当前 Servlet 对应的 URL 映射。
    private final String mapping;
    // 被 Wrapper 包装的真正 Servlet。
    private final Servlet servlet;
    // Context 中注册的全局 Filter 列表。
    private final List<Filter> filters;
    // 当前 Wrapper 所属的 Context。
    private final StandardContext context;

    /**
     * 创建一个 Servlet 包装器。
     *
     * @param name Servlet 名称
     * @param mapping URL 映射路径
     * @param servlet 被包装的 Servlet 实例
     * @param filters 当前 Web 应用注册的 Filter 列表
     * @param context 当前 Web 应用上下文
     */
    public StandardWrapper(String name, String mapping, Servlet servlet, List<Filter> filters, StandardContext context) {
        // 保存 Servlet 名称。
        this.name = name;
        // 保存 URL 映射。
        this.mapping = mapping;
        // 保存 Servlet 实例。
        this.servlet = servlet;
        // 保存 Filter 列表引用。
        this.filters = filters;
        // 保存 Context 引用，用于触发 RequestListener。
        this.context = context;
    }

    /**
     * 返回 Wrapper 名称，也就是 Servlet 名称。
     *
     * @return Wrapper 名称
     */
    @Override
    public String getName() {
        // 返回 Wrapper 名称。
        return name;
    }

    /**
     * 返回当前 Wrapper 对应的 URL 映射。
     *
     * @return URL 映射路径
     */
    public String getMapping() {
        // 返回 URL 映射路径。
        return mapping;
    }

    /**
     * 调用真正的业务 Servlet。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    public void service(HttpRequest request, HttpResponse response) throws Exception {
        // 请求进入 Servlet 前，先通知 RequestListener 请求开始。
        context.fireRequestInitialized(request);
        // 确保无论业务是否抛异常，请求结束事件都会触发。
        try {
            // 每次请求都创建新的 FilterChain，避免并发请求共享 position 状态。
            new ApplicationFilterChain(filters, servlet).doFilter(request, response);
        } finally {
            // 请求处理结束后，通知 RequestListener 请求结束。
            context.fireRequestDestroyed(request);
        }
    }

    /**
     * 初始化当前 Wrapper 中持有的 Servlet。
     */
    @Override
    protected void startInternal() throws Exception {
        // Servlet 初始化钩子。示例 Servlet 没做事，但框架应该提供这个时机。
        servlet.init();
    }

    /**
     * 销毁当前 Wrapper 中持有的 Servlet。
     */
    @Override
    protected void stopInternal() throws Exception {
        // Servlet 销毁钩子，用于释放资源。
        servlet.destroy();
    }
}
