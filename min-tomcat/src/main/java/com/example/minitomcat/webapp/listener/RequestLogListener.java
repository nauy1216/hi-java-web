package com.example.minitomcat.webapp.listener;

import com.example.minitomcat.listener.RequestEvent;
import com.example.minitomcat.listener.RequestListener;

/**
 * 示例请求 Listener。
 *
 * <p>它会在每个请求开始和结束时打印日志，用来观察 Listener 与 Filter 的执行位置。</p>
 */
public final class RequestLogListener implements RequestListener {
    /**
     * 请求开始时打印日志。
     *
     * @param event 请求事件
     */
    @Override
    public void requestInitialized(RequestEvent event) {
        System.out.println("[Listener] request initialized: "
                + event.getRequest().getMethod() + " " + event.getRequest().getPath());
    }

    /**
     * 请求结束时打印日志。
     *
     * @param event 请求事件
     */
    @Override
    public void requestDestroyed(RequestEvent event) {
        System.out.println("[Listener] request destroyed: "
                + event.getRequest().getMethod() + " " + event.getRequest().getPath());
    }
}
