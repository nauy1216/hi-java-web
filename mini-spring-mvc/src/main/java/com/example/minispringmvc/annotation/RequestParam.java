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
// 运行时保留注解，参数解析器才能通过反射读取参数绑定配置。
@Retention(RetentionPolicy.RUNTIME)
// @RequestParam 只能标在 Controller 方法参数上。
@Target(ElementType.PARAMETER)
public @interface RequestParam {
    /**
     * 默认值哨兵。
     *
     * <p>Java 注解属性不能使用 null，所以这里用一个几乎不会被用户手写出来的字符串
     * 表示“没有设置 defaultValue”。</p>
     */
    // 用特殊字符串表示没有默认值，因为注解属性不能写 null。
    String DEFAULT_NONE = "\n\t\t\n\t\t\n__mini_spring_mvc_default_none__\n\t\t\t\t\n";

    /**
     * 请求参数名称。
     *
     * @return 参数名
     */
    // 保存请求参数名称，例如 @RequestParam("page")。
    String value();

    /**
     * 参数是否必填。
     *
     * <p>如果为 true 且请求中没有该参数，框架会返回 400。</p>
     *
     * @return 是否必填
     */
    // 控制参数缺失时是否抛出 BadRequestException。
    boolean required() default true;

    /**
     * 参数默认值。
     *
     * <p>设置默认值后，如果请求中没有传该参数，就使用默认值进行类型转换。</p>
     *
     * @return 默认值
     */
    // 保存参数默认值，未设置时使用 DEFAULT_NONE 作为哨兵值。
    String defaultValue() default DEFAULT_NONE;
}
