package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记 Java 配置类。
 *
 * <p>配置类本身也会作为 Bean 交给容器管理，配置类中的 {@code @Bean} 方法返回值
 * 也会被注册成容器 Bean。</p>
 */
// 运行时保留注解，容器扫描时才能识别配置类。
@Retention(RetentionPolicy.RUNTIME)
// @Configuration 只能标在类上。
@Target(ElementType.TYPE)
public @interface Configuration {
    /**
     * 指定配置类 Bean 名称。
     *
     * <p>如果不指定，默认使用类名首字母小写。</p>
     *
     * @return 配置类 Bean 名称
     */
    // value 用来指定配置类本身注册到容器中的 Bean 名称。
    String value() default "";
}
