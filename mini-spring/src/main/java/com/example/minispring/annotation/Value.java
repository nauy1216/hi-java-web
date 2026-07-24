package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 配置值注入注解。
 *
 * <p>支持 {@code ${key}} 和 {@code ${key:defaultValue}} 两种形式。
 * 底层通过 Environment 读取配置，并通过 ConversionService 转换成字段类型。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Value {
    /**
     * 配置表达式，例如 {@code ${app.name}}。
     *
     * @return 配置表达式
     */
    String value();
}
