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
// 运行时保留注解，容器扫描配置类时才能发现 @Bean 方法。
@Retention(RetentionPolicy.RUNTIME)
// @Bean 只能标在方法上。
@Target(ElementType.METHOD)
public @interface Bean {
    /**
     * 指定 Bean 名称。
     *
     * <p>如果不指定，默认使用方法名作为 Bean 名称。</p>
     *
     * @return Bean 名称
     */
    // value 用来指定 @Bean 方法创建出的 Bean 名称。
    String value() default "";
}
