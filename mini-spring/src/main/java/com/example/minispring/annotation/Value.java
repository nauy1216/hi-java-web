package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 配置值注入注解。
 *
 * <p>当前只支持 {@code ${key}} 形式，从 {@code application.properties} 中读取。</p>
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
