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
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Scope {
    /**
     * scope 名称。
     *
     * @return {@code singleton} 或 {@code prototype}
     */
    String value();
}
