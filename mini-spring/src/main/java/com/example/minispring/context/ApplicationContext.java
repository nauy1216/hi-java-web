package com.example.minispring.context;

import com.example.minispring.context.event.ApplicationEvent;

/**
 * 应用上下文接口。
 *
 * <p>它是使用者接触 mini-spring 容器的主要入口。</p>
 */
public interface ApplicationContext extends AutoCloseable {
    /**
     * 按 Bean 名称获取对象。
     *
     * @param name Bean 名称
     * @return Bean 实例
     */
    Object getBean(String name);

    /**
     * 按 Bean 名称和类型获取对象。
     *
     * @param name Bean 名称
     * @param type Bean 类型
     * @return Bean 实例
     * @param <T> Bean 泛型类型
     */
    <T> T getBean(String name, Class<T> type);

    /**
     * 按 Bean 类型获取对象。
     *
     * @param type Bean 类型
     * @return Bean 实例
     * @param <T> Bean 泛型类型
     */
    <T> T getBean(Class<T> type);

    /**
     * 发布应用事件。
     *
     * <p>容器会找到所有匹配该事件类型的 {@code ApplicationListener}，
     * 并在当前线程中同步调用监听器。</p>
     *
     * @param event 要发布的事件
     */
    void publishEvent(ApplicationEvent event);

    /**
     * 关闭容器。
     *
     * <p>关闭时，容器会遍历已经创建好的 singleton Bean。
     * 如果某个 Bean 实现了 {@code DisposableBean}，就调用它的 {@code destroy()} 方法。</p>
     */
    @Override
    void close();
}
