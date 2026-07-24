package com.example.minispring.context;

/**
 * 应用上下文接口。
 *
 * <p>它是使用者接触 mini-spring 容器的主要入口。</p>
 */
public interface ApplicationContext {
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
}
