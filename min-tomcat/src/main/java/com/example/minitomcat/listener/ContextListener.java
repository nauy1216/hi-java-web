package com.example.minitomcat.listener;

/**
 * Context 生命周期 Listener。
 *
 * <p>类似 Servlet 规范中的 ServletContextListener，用来监听 Web 应用启动和停止。</p>
 */
public interface ContextListener {
    /**
     * Web 应用启动完成时调用。
     *
     * @param event Context 事件
     * @throws Exception 监听器处理失败时抛出
     */
    default void contextInitialized(ContextEvent event) throws Exception {
    }

    /**
     * Web 应用即将停止时调用。
     *
     * @param event Context 事件
     * @throws Exception 监听器处理失败时抛出
     */
    default void contextDestroyed(ContextEvent event) throws Exception {
    }
}
