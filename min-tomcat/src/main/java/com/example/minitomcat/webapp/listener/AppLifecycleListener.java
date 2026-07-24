package com.example.minitomcat.webapp.listener;

import com.example.minitomcat.listener.ContextEvent;
import com.example.minitomcat.listener.ContextListener;

/**
 * 示例应用生命周期 Listener。
 *
 * <p>它会在 Web 应用启动和停止时打印日志。</p>
 */
public final class AppLifecycleListener implements ContextListener {
    /**
     * Web 应用启动时打印日志。
     *
     * @param event Context 事件
     */
    @Override
    public void contextInitialized(ContextEvent event) {
        System.out.println("[Listener] context initialized: " + event.getContext().getName());
    }

    /**
     * Web 应用停止时打印日志。
     *
     * @param event Context 事件
     */
    @Override
    public void contextDestroyed(ContextEvent event) {
        System.out.println("[Listener] context destroyed: " + event.getContext().getName());
    }
}
