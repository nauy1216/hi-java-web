package com.example.minitomcat.container;

import com.example.minitomcat.core.LifecycleBase;
import com.example.minitomcat.filter.Filter;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.listener.ContextEvent;
import com.example.minitomcat.listener.ContextListener;
import com.example.minitomcat.listener.RequestEvent;
import com.example.minitomcat.listener.RequestListener;
import com.example.minitomcat.servlet.Servlet;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 简化版 Context，代表一个 Web 应用。
 *
 * <p>真实 Tomcat 中 Context 会管理 Servlet、Filter、Listener、Session、
 * 静态资源等。本项目只保留 Servlet 映射，重点展示请求路径如何找到 Servlet。</p>
 */
public final class StandardContext extends LifecycleBase implements Container {
    // Context 名称，例如 ROOT。
    private final String name;

    // key 是 URL mapping，例如 "/"、"/echo"；value 是包装后的 Servlet。
    private final Map<String, StandardWrapper> wrappers = new LinkedHashMap<>();

    // 当前 Web 应用下的全局 Filter。注册顺序就是执行顺序。
    private final List<Filter> filters = new ArrayList<>();

    // 当前 Web 应用下的 Context 生命周期 Listener。
    private final List<ContextListener> contextListeners = new ArrayList<>();

    // 当前 Web 应用下的 Request 请求 Listener。
    private final List<RequestListener> requestListeners = new ArrayList<>();

    /**
     * 创建一个 Web 应用上下文。
     *
     * @param name Context 名称，例如 ROOT
     */
    public StandardContext(String name) {
        // 保存 Context 名称。
        this.name = name;
    }

    /**
     * 返回 Context 名称。
     *
     * @return 当前 Context 的名称
     */
    @Override
    public String getName() {
        // 返回 Context 名称。
        return name;
    }

    /**
     * 把 URL 映射和 Servlet 实例注册到当前 Web 应用。
     *
     * @param mapping URL 映射路径
     * @param name Servlet 名称
     * @param servlet Servlet 实例
     */
    public void addServlet(String mapping, String name, Servlet servlet) {
        // 先把 URL 映射标准化。
        String normalized = normalizePath(mapping);
        // 创建 Wrapper 包装 Servlet，并按映射路径保存。
        wrappers.put(normalized, new StandardWrapper(name, normalized, servlet, filters, this));
    }

    /**
     * 注册一个全局 Filter。
     *
     * @param filter Filter 实例
     */
    public void addFilter(Filter filter) {
        // 按注册顺序保存 Filter。
        filters.add(filter);
    }

    /**
     * 注册 Context 生命周期 Listener。
     *
     * @param listener Context Listener 实例
     */
    public void addContextListener(ContextListener listener) {
        // 保存 Context 生命周期监听器。
        contextListeners.add(listener);
    }

    /**
     * 注册 Request 请求 Listener。
     *
     * @param listener Request Listener 实例
     */
    public void addRequestListener(RequestListener listener) {
        // 保存请求生命周期监听器。
        requestListeners.add(listener);
    }

    /**
     * 根据请求路径查找对应 Wrapper。
     *
     * @param requestPath 请求路径
     * @return 匹配到的 Wrapper，找不到时返回 {@code null}
     */
    public StandardWrapper findWrapper(String requestPath) {
        // 标准化请求路径后按精确匹配查找 Wrapper。
        return wrappers.get(normalizePath(requestPath));
    }

    /**
     * 通知所有 Request Listener：请求开始。
     *
     * @param request 当前请求
     */
    public void fireRequestInitialized(HttpRequest request) throws Exception {
        // 创建请求事件对象。
        RequestEvent event = new RequestEvent(this, request);
        // 按注册顺序通知请求开始。
        for (RequestListener listener : requestListeners) {
            // 调用单个监听器的 requestInitialized。
            listener.requestInitialized(event);
        }
    }

    /**
     * 通知所有 Request Listener：请求结束。
     *
     * @param request 当前请求
     */
    public void fireRequestDestroyed(HttpRequest request) throws Exception {
        // 创建请求事件对象。
        RequestEvent event = new RequestEvent(this, request);
        // 请求结束通知按反向顺序执行。
        for (int i = requestListeners.size() - 1; i >= 0; i--) {
            // 调用单个监听器的 requestDestroyed。
            requestListeners.get(i).requestDestroyed(event);
        }
    }

    /**
     * 启动当前 Context 下注册的所有 Wrapper。
     */
    @Override
    protected void startInternal() throws Exception {
        // Context 启动时先通知 Listener，模拟 Web 应用启动事件。
        ContextEvent event = new ContextEvent(this);
        // 按注册顺序通知应用启动。
        for (ContextListener listener : contextListeners) {
            // 调用单个 Context Listener。
            listener.contextInitialized(event);
        }

        // Context 启动时先初始化 Filter，再初始化 Servlet。
        for (Filter filter : filters) {
            // 调用 Filter 初始化方法。
            filter.init();
        }

        // Context 启动时初始化所有 Wrapper，Wrapper 再初始化 Servlet。
        for (StandardWrapper wrapper : wrappers.values()) {
            // 启动单个 Wrapper。
            wrapper.start();
        }
    }

    /**
     * 停止当前 Context 下注册的所有 Wrapper。
     */
    @Override
    protected void stopInternal() throws Exception {
        // Context 停止时销毁所有 Servlet。
        for (StandardWrapper wrapper : wrappers.values()) {
            // 停止单个 Wrapper。
            wrapper.stop();
        }

        // Servlet 销毁后再销毁 Filter，顺序和启动方向相反。
        for (Filter filter : filters) {
            // 调用 Filter 销毁方法。
            filter.destroy();
        }

        // 最后通知 Context Listener 应用停止，顺序和启动方向相反。
        ContextEvent event = new ContextEvent(this);
        // 倒序通知 Context Listener。
        for (int i = contextListeners.size() - 1; i >= 0; i--) {
            // 调用单个监听器的 contextDestroyed。
            contextListeners.get(i).contextDestroyed(event);
        }
    }

    /**
     * 统一路径格式，避免 "/echo/" 和 "echo" 这类写法导致映射失败。
     *
     * @param path 原始路径
     * @return 标准化后的路径
     */
    private static String normalizePath(String path) {
        // 空路径统一映射到根路径。
        if (path == null || path.isBlank() || "/".equals(path)) {
            // 返回根路径。
            return "/";
        }
        // 没有以 / 开头时补上 /。
        String normalized = path.startsWith("/") ? path : "/" + path;
        // 去掉末尾多余的 /，但保留根路径本身。
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            // 删除最后一个斜杠。
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        // 返回标准化路径。
        return normalized;
    }
}
