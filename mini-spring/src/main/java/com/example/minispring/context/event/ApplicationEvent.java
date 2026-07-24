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
    private final Object source;
    private final Instant timestamp;

    /**
     * 创建事件。
     *
     * @param source 事件源，表示是谁发布了这个事件
     */
    protected ApplicationEvent(Object source) {
        this.source = source;
        this.timestamp = Instant.now();
    }

    /**
     * 获取事件源。
     *
     * @return 事件源对象
     */
    public Object getSource() {
        return source;
    }

    /**
     * 获取事件创建时间。
     *
     * @return 事件创建时间
     */
    public Instant getTimestamp() {
        return timestamp;
    }
}
