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
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PostMapping {
    /**
     * 请求路径。
     *
     * @return 请求路径
     */
    String value() default "";
}
