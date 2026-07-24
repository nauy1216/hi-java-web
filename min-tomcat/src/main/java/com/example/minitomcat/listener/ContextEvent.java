package com.example.minitomcat.listener;

import com.example.minitomcat.container.StandardContext;

/**
 * Context 生命周期事件。
 *
 * <p>当 Web 应用启动或停止时，容器会创建这个事件并通知 Listener。</p>
 */
public final class ContextEvent {
    private final StandardContext context;

    /**
     * 创建 Context 事件。
     *
     * @param context 触发事件的 Web 应用上下文
     */
    public ContextEvent(StandardContext context) {
        this.context = context;
    }

    /**
     * 获取触发事件的 Context。
     *
     * @return Web 应用上下文
     */
    public StandardContext getContext() {
        return context;
    }
}
