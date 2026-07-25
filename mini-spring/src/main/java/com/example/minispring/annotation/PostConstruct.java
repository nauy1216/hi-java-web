package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Bean 初始化方法注解。
 *
 * <p>属性注入完成后，容器会调用标注了 {@code @PostConstruct} 的无参方法。</p>
 */
// 运行时保留注解，容器初始化 Bean 时才能通过反射找到初始化方法。
@Retention(RetentionPolicy.RUNTIME)
// @PostConstruct 只能标在方法上。
@Target(ElementType.METHOD)
public @interface PostConstruct {
}
