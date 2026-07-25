package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Bean 作用域注解。
 *
 * <p>当前 mini-spring 支持两个作用域：</p>
 *
 * <ul>
 *   <li>{@code singleton}: 单例，容器中只创建一个实例</li>
 *   <li>{@code prototype}: 原型，每次 getBean 都创建新实例</li>
 * </ul>
 */
// 运行时保留注解，容器注册 BeanDefinition 时才能解析作用域。
@Retention(RetentionPolicy.RUNTIME)
// @Scope 当前支持标在类上。
@Target(ElementType.TYPE)
public @interface Scope {
    /**
     * scope 名称。
     *
     * @return {@code singleton} 或 {@code prototype}
     */
    // value 保存 scope 名称，例如 singleton 或 prototype。
    String value();
}
