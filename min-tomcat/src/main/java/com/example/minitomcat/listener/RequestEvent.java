package com.example.minitomcat.listener;

import com.example.minitomcat.container.StandardContext;
import com.example.minitomcat.http.HttpRequest;

/**
 * Request 请求事件。
 *
 * <p>每次请求进入或离开容器时，都会把当前 Context 和 HttpRequest 放到事件对象中。</p>
 */
public final class RequestEvent {
    private final StandardContext context;
    private final HttpRequest request;

    /**
     * 创建请求事件。
     *
     * @param context 当前 Web 应用上下文
     * @param request 当前 HTTP 请求对象
     */
    public RequestEvent(StandardContext context, HttpRequest request) {
        this.context = context;
        this.request = request;
    }

    /**
     * 获取当前 Context。
     *
     * @return Web 应用上下文
     */
    public StandardContext getContext() {
        return context;
    }

    /**
     * 获取当前请求对象。
     *
     * @return HTTP 请求对象
     */
    public HttpRequest getRequest() {
        return request;
    }
}
