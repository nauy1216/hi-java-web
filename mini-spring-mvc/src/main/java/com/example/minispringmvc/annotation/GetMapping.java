package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * GET 请求快捷映射注解。
 *
 * <p>{@code @GetMapping("/students")} 等价于
 * {@code @RequestMapping(value = "/students", method = RequestMethod.GET)}。
 * 真实 Spring MVC 中也提供了这类组合注解，用来减少重复代码。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GetMapping {
    /**
     * 请求路径。
     *
     * @return 请求路径
     */
    String value() default "";
}
