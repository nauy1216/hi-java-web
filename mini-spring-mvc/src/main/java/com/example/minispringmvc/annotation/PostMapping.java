package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * POST 请求快捷映射注解。
 *
 * <p>{@code @PostMapping("/students")} 等价于
 * {@code @RequestMapping(value = "/students", method = RequestMethod.POST)}。</p>
 */
// 运行时保留注解，HandlerMapping 才能通过反射发现 POST 接口。
@Retention(RetentionPolicy.RUNTIME)
// @PostMapping 只允许标在 Controller 方法上。
@Target(ElementType.METHOD)
public @interface PostMapping {
    /**
     * 请求路径。
     *
     * @return 请求路径
     */
    // 保存 POST 接口路径。
    String value() default "";
}
