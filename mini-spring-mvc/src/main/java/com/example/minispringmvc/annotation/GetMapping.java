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
// 运行时保留注解，HandlerMapping 才能通过反射发现 GET 接口。
@Retention(RetentionPolicy.RUNTIME)
// @GetMapping 只允许标在 Controller 方法上。
@Target(ElementType.METHOD)
public @interface GetMapping {
    /**
     * 请求路径。
     *
     * @return 请求路径
     */
    // 保存 GET 接口路径。
    String value() default "";
}
