package com.example.minitomcat.webapp.listener;

import com.example.minitomcat.listener.ContextEvent;
import com.example.minitomcat.listener.ContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 示例应用生命周期 Listener。
 *
 * <p>它会在 Web 应用启动和停止时打印日志。</p>
 */
public final class AppLifecycleListener implements ContextListener {
    // 日志对象，用于打印 Web 应用生命周期事件。
    private static final Logger log = LoggerFactory.getLogger(AppLifecycleListener.class);

    /**
     * Web 应用启动时打印日志。
     *
     * @param event Context 事件
     */
    @Override
    public void contextInitialized(ContextEvent event) {
        // 打印 Context 启动日志。
        log.info("[Listener] context initialized: {}", event.getContext().getName());
    }

    /**
     * Web 应用停止时打印日志。
     *
     * @param event Context 事件
     */
    @Override
    public void contextDestroyed(ContextEvent event) {
        // 打印 Context 停止日志。
        log.info("[Listener] context destroyed: {}", event.getContext().getName());
    }
}
