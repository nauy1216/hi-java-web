package com.example.minispringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 请求体注解。
 *
 * <p>标在 Controller 方法参数上，表示参数值来自 HTTP 请求体。
 * 当前教学版支持两种形式：参数类型是 String 时读取原始文本，
 * 参数类型是普通 Java 对象时使用 Jackson 把 JSON 反序列化成对象。</p>
 */
// 运行时保留注解，参数解析器才能通过反射识别请求体参数。
@Retention(RetentionPolicy.RUNTIME)
// @RequestBody 只能标在 Controller 方法参数上。
@Target(ElementType.PARAMETER)
public @interface RequestBody {
}
