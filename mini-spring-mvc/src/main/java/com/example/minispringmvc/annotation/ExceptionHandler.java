package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Controller 异常处理方法注解。
 *
 * <p>当前教学版只支持 Controller 内部的局部异常处理方法。
 * 当同一个 Controller 的接口方法抛出异常时，DispatcherServlet 会查找标注了
 * {@code @ExceptionHandler} 的方法，并把异常交给它处理。</p>
 */
// 运行时保留注解，异常解析器才能通过反射查找异常处理方法。
@Retention(RetentionPolicy.RUNTIME)
// @ExceptionHandler 只允许标在 Controller 方法上。
@Target(ElementType.METHOD)
public @interface ExceptionHandler {
    /**
     * 该方法支持处理的异常类型。
     *
     * <p>如果不填写，框架会尝试从异常处理方法的第一个参数推断异常类型。</p>
     *
     * @return 异常类型数组
     */
    // 保存当前方法能够处理的异常类型列表。
    Class<? extends Throwable>[] value() default {};
}
