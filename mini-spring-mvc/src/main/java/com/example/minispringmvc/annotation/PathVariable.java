package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 路径变量注解。
 *
 * <p>用于从 URL 路径中读取变量。例如接口路径是 {@code /students/{id}}，
 * 浏览器访问 {@code /students/1} 时，{@code id} 的值就是 {@code 1}。</p>
 */
// 运行时保留注解，参数解析器才能通过反射读取变量名。
@Retention(RetentionPolicy.RUNTIME)
// @PathVariable 只能标在 Controller 方法参数上。
@Target(ElementType.PARAMETER)
public @interface PathVariable {
    /**
     * 路径变量名称。
     *
     * @return 变量名
     */
    // 保存路径变量名称，例如 @PathVariable("id")。
    String value();
}
