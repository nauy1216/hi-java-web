package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 声明一个由配置方法创建的 Bean。
 *
 * <p>{@code @Bean} 标在 {@code @Configuration} 类的方法上。
 * 容器启动时会调用这个方法，并把方法返回值放入容器管理。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Bean {
    /**
     * 指定 Bean 名称。
     *
     * <p>如果不指定，默认使用方法名作为 Bean 名称。</p>
     *
     * @return Bean 名称
     */
    String value() default "";
}
