package com.example.minitomcat.webapp.listener;

import com.example.minitomcat.listener.RequestEvent;
import com.example.minitomcat.listener.RequestListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 示例请求 Listener。
 *
 * <p>它会在每个请求开始和结束时打印日志，用来观察 Listener 与 Filter 的执行位置。</p>
 */
public final class RequestLogListener implements RequestListener {
    // 日志对象，用于打印请求生命周期事件。
    private static final Logger log = LoggerFactory.getLogger(RequestLogListener.class);

    /**
     * 请求开始时打印日志。
     *
     * @param event 请求事件
     */
    @Override
    public void requestInitialized(RequestEvent event) {
        // 打印请求进入容器时的方法和路径。
        log.info("[Listener] request initialized: {} {}",
                event.getRequest().getMethod(), event.getRequest().getPath());
    }

    /**
     * 请求结束时打印日志。
     *
     * @param event 请求事件
     */
    @Override
    public void requestDestroyed(RequestEvent event) {
        // 打印请求离开容器时的方法和路径。
        log.info("[Listener] request destroyed: {} {}",
                event.getRequest().getMethod(), event.getRequest().getPath());
    }
}
