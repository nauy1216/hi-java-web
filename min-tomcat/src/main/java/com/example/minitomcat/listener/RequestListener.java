package com.example.minitomcat.listener;

/**
 * Request Listener。
 *
 * <p>类似 Servlet 规范中的 ServletRequestListener，用来监听请求开始和请求结束。</p>
 */
public interface RequestListener {
    /**
     * 请求刚进入容器时调用。
     *
     * @param event 请求事件
     * @throws Exception 监听器处理失败时抛出
     */
    default void requestInitialized(RequestEvent event) throws Exception {
        // 默认不处理请求开始事件，具体 Listener 可以按需覆盖。
    }

    /**
     * 请求处理完成后调用。
     *
     * @param event 请求事件
     * @throws Exception 监听器处理失败时抛出
     */
    default void requestDestroyed(RequestEvent event) throws Exception {
        // 默认不处理请求结束事件，具体 Listener 可以按需覆盖。
    }
}
