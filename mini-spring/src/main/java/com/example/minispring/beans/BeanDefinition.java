package com.example.minispring.beans;

import java.lang.reflect.Method;

/**
 * Bean 定义信息。
 *
 * <p>真实 Spring 的 BeanDefinition 非常复杂，包含 scope、lazy、initMethod、
 * constructor args 等大量信息。mini-spring 先保存 Bean 名称、Class、scope、primary 标记，
 * 以及可选的 {@code @Bean} 工厂方法信息。</p>
 */
public final class BeanDefinition {
    private final String beanName;
    private final Class<?> beanClass;
    private final String scope;
    private final boolean primary;
    private final String factoryBeanName;
    private final Method factoryMethod;

    /**
     * 创建 BeanDefinition。
     *
     * @param beanName Bean 名称
     * @param beanClass Bean 类型
     * @param scope Bean 作用域
     * @param primary 是否是同类型 Bean 中的默认优先 Bean
     */
    public BeanDefinition(String beanName, Class<?> beanClass, String scope, boolean primary) {
        this(beanName, beanClass, scope, primary, null, null);
    }

    /**
     * 创建由 {@code @Bean} 工厂方法声明的 BeanDefinition。
     *
     * @param beanName Bean 名称
     * @param beanClass Bean 类型，通常是 @Bean 方法返回值类型
     * @param scope Bean 作用域
     * @param primary 是否是同类型 Bean 中的默认优先 Bean
     * @param factoryBeanName 工厂 Bean 名称，也就是 @Configuration 配置类 Bean 名称
     * @param factoryMethod 工厂方法，也就是标注 @Bean 的方法
     */
    public BeanDefinition(String beanName, Class<?> beanClass, String scope, boolean primary,
                          String factoryBeanName, Method factoryMethod) {
        this.beanName = beanName;
        this.beanClass = beanClass;
        this.scope = scope;
        this.primary = primary;
        this.factoryBeanName = factoryBeanName;
        this.factoryMethod = factoryMethod;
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
     * 判断这个 Bean 是否被标记为默认优先 Bean。
     *
     * @return 标记了 {@code @Primary} 返回 true
     */
    public boolean isPrimary() {
        return primary;
    }

    /**
     * 判断这个 Bean 是否来自 {@code @Bean} 工厂方法。
     *
     * @return 来自 @Bean 方法返回 true
     */
    public boolean isFactoryMethodBean() {
        return factoryMethod != null;
    }

    /**
     * 获取工厂 Bean 名称。
     *
     * @return 工厂 Bean 名称
     */
    public String getFactoryBeanName() {
        return factoryBeanName;
    }

    /**
     * 获取工厂方法。
     *
     * @return 工厂方法
     */
    public Method getFactoryMethod() {
        return factoryMethod;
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
