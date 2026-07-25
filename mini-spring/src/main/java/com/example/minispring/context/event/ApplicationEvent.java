package com.example.minispring.context.event;

import java.time.Instant;

/**
 * 应用事件基类。
 *
 * <p>事件用来表达“系统里发生了一件事”。比如用户创建成功、订单支付成功、
 * 容器启动完成等，都可以定义成一个事件。</p>
 *
 * <p>事件本身只保存事实数据，不应该直接写复杂业务逻辑。
 * 复杂处理逻辑应该放到 {@link ApplicationListener} 监听器里。</p>
 */
public abstract class ApplicationEvent {
    // 保存事件源，表示是谁触发或发布了这个事件。
    private final Object source;
    // 保存事件创建时间，方便观察事件发生顺序。
    private final Instant timestamp;

    /**
     * 创建事件。
     *
     * @param source 事件源，表示是谁发布了这个事件
     */
    protected ApplicationEvent(Object source) {
        // 记录调用方传入的事件源。
        this.source = source;
        // 记录当前时间作为事件创建时间。
        this.timestamp = Instant.now();
    }

    /**
     * 获取事件源。
     *
     * @return 事件源对象
     */
    public Object getSource() {
        // 返回事件源对象。
        return source;
    }

    /**
     * 获取事件创建时间。
     *
     * @return 事件创建时间
     */
    public Instant getTimestamp() {
        // 返回事件创建时间。
        return timestamp;
    }
}
