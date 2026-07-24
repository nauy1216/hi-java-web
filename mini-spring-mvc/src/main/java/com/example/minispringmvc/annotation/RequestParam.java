package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 请求参数注解。
 *
 * <p>标在 Controller 方法参数上，表示该参数的值来自 HTTP 请求参数。
 * 例如浏览器访问 {@code /students?id=1} 时，框架可以把参数 {@code id} 绑定到方法参数上。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface RequestParam {
    /**
     * 默认值哨兵。
     *
     * <p>Java 注解属性不能使用 null，所以这里用一个几乎不会被用户手写出来的字符串
     * 表示“没有设置 defaultValue”。</p>
     */
    String DEFAULT_NONE = "\n\t\t\n\t\t\n__mini_spring_mvc_default_none__\n\t\t\t\t\n";

    /**
     * 请求参数名称。
     *
     * @return 参数名
     */
    String value();

    /**
     * 参数是否必填。
     *
     * <p>如果为 true 且请求中没有该参数，框架会返回 400。</p>
     *
     * @return 是否必填
     */
    boolean required() default true;

    /**
     * 参数默认值。
     *
     * <p>设置默认值后，如果请求中没有传该参数，就使用默认值进行类型转换。</p>
     *
     * @return 默认值
     */
    String defaultValue() default DEFAULT_NONE;
}
