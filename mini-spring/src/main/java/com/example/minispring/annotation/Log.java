package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 简化版日志切面标记。
 *
 * <p>把 {@code @Log} 标在类上，表示这个 Bean 的所有接口方法都需要打印日志；
 * 把 {@code @Log} 标在方法上，表示只增强这一个方法。</p>
 *
 * <p>mini-spring 当前通过 JDK 动态代理实现 AOP，所以被增强的 Bean 必须实现至少一个接口。</p>
 */
// 运行时保留注解，BeanPostProcessor 才能判断类或方法是否需要 AOP 增强。
@Retention(RetentionPolicy.RUNTIME)
// @Log 可以标在类上，也可以标在方法上。
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Log {
}
