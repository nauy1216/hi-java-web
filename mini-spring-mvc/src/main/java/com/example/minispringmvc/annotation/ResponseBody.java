package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 响应体注解。
 *
 * <p>标了这个注解的方法，返回值会被 mini-spring-mvc 直接写入 HTTP 响应体。
 * 当前最小闭环先支持字符串返回，后续再扩展 JSON、视图等返回值处理。</p>
 */
// 运行时保留注解，返回值处理器才能判断是否直接写响应体。
@Retention(RetentionPolicy.RUNTIME)
// 可以标在类上影响整个 Controller，也可以标在单个方法上。
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface ResponseBody {
}
