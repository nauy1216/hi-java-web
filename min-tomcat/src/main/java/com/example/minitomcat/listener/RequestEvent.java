package com.example.minitomcat.listener;

import com.example.minitomcat.container.StandardContext;
import com.example.minitomcat.http.HttpRequest;

/**
 * Request 请求事件。
 *
 * <p>每次请求进入或离开容器时，都会把当前 Context 和 HttpRequest 放到事件对象中。</p>
 */
public final class RequestEvent {
    // 保存当前请求所属的 Web 应用上下文。
    private final StandardContext context;
    // 保存当前 HTTP 请求对象。
    private final HttpRequest request;

    /**
     * 创建请求事件。
     *
     * @param context 当前 Web 应用上下文
     * @param request 当前 HTTP 请求对象
     */
    public RequestEvent(StandardContext context, HttpRequest request) {
        // 记录当前 Context。
        this.context = context;
        // 记录当前请求。
        this.request = request;
    }

    /**
     * 获取当前 Context。
     *
     * @return Web 应用上下文
     */
    public StandardContext getContext() {
        // 返回当前 Context。
        return context;
    }

    /**
     * 获取当前请求对象。
     *
     * @return HTTP 请求对象
     */
    public HttpRequest getRequest() {
        // 返回当前 HTTP 请求。
        return request;
    }
}
