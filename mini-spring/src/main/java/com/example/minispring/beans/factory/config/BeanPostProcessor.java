package com.example.minispring.beans.factory.config;

/**
 * Bean 初始化前后的扩展点。
 *
 * <p>真实 Spring 中很多能力都基于 BeanPostProcessor，例如 AOP 代理、
 * 注解处理、生命周期增强等。mini-spring 先保留最核心的 before/after 两个方法。</p>
 */
public interface BeanPostProcessor {
    /**
     * Bean 初始化方法执行前调用。
     *
     * @param bean 当前 Bean 实例
     * @param beanName Bean 名称
     * @return 处理后的 Bean，通常返回原对象
     */
    default Object postProcessBeforeInitialization(Object bean, String beanName) {
        // 默认不做任何处理，直接返回原 Bean。
        return bean;
    }

    /**
     * Bean 初始化方法执行后调用。
     *
     * <p>后续实现 AOP 时，可以在这里返回代理对象。</p>
     *
     * @param bean 当前 Bean 实例
     * @param beanName Bean 名称
     * @return 处理后的 Bean，可能是原对象，也可能是代理对象
     */
    default Object postProcessAfterInitialization(Object bean, String beanName) {
        // 默认不做任何处理，直接返回原 Bean。
        return bean;
    }
}
