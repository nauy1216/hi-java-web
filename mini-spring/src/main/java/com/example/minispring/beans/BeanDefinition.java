package com.example.minispring.beans;

/**
 * Bean 定义信息。
 *
 * <p>真实 Spring 的 BeanDefinition 非常复杂，包含 scope、lazy、initMethod、
 * constructor args 等大量信息。mini-spring 先只保存 Bean 名称和 Class。</p>
 */
public final class BeanDefinition {
    private final String beanName;
    private final Class<?> beanClass;

    /**
     * 创建 BeanDefinition。
     *
     * @param beanName Bean 名称
     * @param beanClass Bean 类型
     */
    public BeanDefinition(String beanName, Class<?> beanClass) {
        this.beanName = beanName;
        this.beanClass = beanClass;
    }

    /**
     * 获取 Bean 名称。
     *
     * @return Bean 名称
     */
    public String getBeanName() {
        return beanName;
    }

    /**
     * 获取 Bean 类型。
     *
     * @return Bean Class
     */
    public Class<?> getBeanClass() {
        return beanClass;
    }
}
