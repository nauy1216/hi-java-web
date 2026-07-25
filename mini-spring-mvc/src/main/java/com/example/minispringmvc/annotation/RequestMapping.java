package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 请求映射注解。
 *
 * <p>这个注解负责把“HTTP 请求”绑定到“Controller 方法”。</p>
 *
 * <p>它可以标在类上，也可以标在方法上：</p>
 *
 * <ul>
 *   <li>标在类上：通常表示统一路径前缀，例如 {@code /api}</li>
 *   <li>标在方法上：表示具体接口路径，例如 {@code /hello}</li>
 * </ul>
 */
// 运行时保留注解，HandlerMapping 才能通过反射解析请求路径。
@Retention(RetentionPolicy.RUNTIME)
// 允许标在类上作为路径前缀，也允许标在方法上作为具体接口。
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface RequestMapping {
    /**
     * 请求路径。
     *
     * <p>为了让注解写起来简洁，这里只提供一个 value。
     * 例如 {@code @RequestMapping("/hello")}。</p>
     *
     * @return 请求路径
     */
    // 保存请求路径，默认空字符串表示当前层级没有额外路径。
    String value() default "";

    /**
     * 支持的 HTTP 请求方法。
     *
     * <p>空数组表示 GET 和 POST 都支持。后续实现 {@code @GetMapping}
     * 和 {@code @PostMapping} 时，可以在它们内部固定这个值。</p>
     *
     * @return 支持的请求方法
     */
    // 保存支持的 HTTP 方法，空数组由 HandlerMapping 解释为支持全部方法。
    RequestMethod[] method() default {};
}
