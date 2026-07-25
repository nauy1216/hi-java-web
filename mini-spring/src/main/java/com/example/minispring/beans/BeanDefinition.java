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
    // Bean 在容器中的唯一名称，例如 studentService。
    private final String beanName;
    // Bean 对应的 Java 类型。
    private final Class<?> beanClass;
    // Bean 作用域，目前支持 singleton 和 prototype。
    private final String scope;
    // 是否作为同类型 Bean 的默认优先候选。
    private final boolean primary;
    // 如果这个 Bean 来自 @Bean 方法，这里保存配置类 Bean 名称。
    private final String factoryBeanName;
    // 如果这个 Bean 来自 @Bean 方法，这里保存具体工厂方法。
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
        // 普通组件 Bean 没有工厂 Bean 和工厂方法，所以后两个参数传 null。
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
        // 保存 Bean 名称。
        this.beanName = beanName;
        // 保存 Bean 类型。
        this.beanClass = beanClass;
        // 保存 Bean 作用域。
        this.scope = scope;
        // 保存 @Primary 标记。
        this.primary = primary;
        // 保存工厂 Bean 名称，普通组件 Bean 这里为 null。
        this.factoryBeanName = factoryBeanName;
        // 保存 @Bean 工厂方法，普通组件 Bean 这里为 null。
        this.factoryMethod = factoryMethod;
    }

    /**
     * 获取 Bean 名称。
     *
     * @return Bean 名称
     */
    public String getBeanName() {
        // 返回 Bean 名称。
        return beanName;
    }

    /**
     * 获取 Bean 类型。
     *
     * @return Bean Class
     */
    public Class<?> getBeanClass() {
        // 返回 Bean 类型。
        return beanClass;
    }

    /**
     * 获取 Bean 作用域。
     *
     * @return Bean scope
     */
    public String getScope() {
        // 返回 Bean 作用域名称。
        return scope;
    }

    /**
     * 判断这个 Bean 是否被标记为默认优先 Bean。
     *
     * @return 标记了 {@code @Primary} 返回 true
     */
    public boolean isPrimary() {
        // 返回是否标记为 primary。
        return primary;
    }

    /**
     * 判断这个 Bean 是否来自 {@code @Bean} 工厂方法。
     *
     * @return 来自 @Bean 方法返回 true
     */
    public boolean isFactoryMethodBean() {
        // 只要工厂方法不为空，就说明这个 Bean 需要通过 @Bean 方法创建。
        return factoryMethod != null;
    }

    /**
     * 获取工厂 Bean 名称。
     *
     * @return 工厂 Bean 名称
     */
    public String getFactoryBeanName() {
        // 返回配置类 Bean 名称。
        return factoryBeanName;
    }

    /**
     * 获取工厂方法。
     *
     * @return 工厂方法
     */
    public Method getFactoryMethod() {
        // 返回 @Bean 工厂方法。
        return factoryMethod;
    }

    /**
     * 判断是否是 singleton。
     *
     * @return 是 singleton 返回 true
     */
    public boolean isSingleton() {
        // scope 字符串等于 singleton 时表示单例 Bean。
        return BeanScope.SINGLETON.equals(scope);
    }

    /**
     * 判断是否是 prototype。
     *
     * @return 是 prototype 返回 true
     */
    public boolean isPrototype() {
        // scope 字符串等于 prototype 时表示每次获取都新建实例。
        return BeanScope.PROTOTYPE.equals(scope);
    }
}
