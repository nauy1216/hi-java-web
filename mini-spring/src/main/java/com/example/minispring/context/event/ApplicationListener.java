package com.example.minispring.context.event;

/**
 * 应用事件监听器。
 *
 * <p>监听器负责处理自己关心的事件。比如 {@code UserCreatedEvent} 发布后，
 * 可以有一个监听器负责发送欢迎消息，另一个监听器负责写审计日志。</p>
 *
 * @param <E> 监听的事件类型
 */
public interface ApplicationListener<E extends ApplicationEvent> {
    /**
     * 处理事件。
     *
     * @param event 事件对象
     */
    // 容器发布匹配事件时，会同步调用这个方法。
    void onApplicationEvent(E event);
}
