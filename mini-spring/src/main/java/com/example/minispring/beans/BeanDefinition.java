package com.example.minispring.beans;

/**
 * Bean 定义信息。
 *
 * <p>真实 Spring 的 BeanDefinition 非常复杂，包含 scope、lazy、initMethod、
 * constructor args 等大量信息。mini-spring 先保存 Bean 名称、Class 和 scope。</p>
 */
public final class BeanDefinition {
    private final String beanName;
    private final Class<?> beanClass;
    private final String scope;

    /**
     * 创建 BeanDefinition。
     *
     * @param beanName Bean 名称
     * @param beanClass Bean 类型
     * @param scope Bean 作用域
     */
    public BeanDefinition(String beanName, Class<?> beanClass, String scope) {
        this.beanName = beanName;
        this.beanClass = beanClass;
        this.scope = scope;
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

    /**
     * 获取 Bean 作用域。
     *
     * @return Bean scope
     */
    public String getScope() {
        return scope;
    }

    /**
     * 判断是否是 singleton。
     *
     * @return 是 singleton 返回 true
     */
    public boolean isSingleton() {
        return BeanScope.SINGLETON.equals(scope);
    }

    /**
     * 判断是否是 prototype。
     *
     * @return 是 prototype 返回 true
     */
    public boolean isPrototype() {
        return BeanScope.PROTOTYPE.equals(scope);
    }
}
