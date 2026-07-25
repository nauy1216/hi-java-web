package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记默认优先 Bean。
 *
 * <p>当一个类型匹配到多个 Bean，且注入点没有使用 {@code @Qualifier} 指定名称时，
 * 容器会优先选择标注了 {@code @Primary} 的 Bean。</p>
 */
// 运行时保留注解，容器按类型解析依赖时才能读取 primary 标记。
@Retention(RetentionPolicy.RUNTIME)
// @Primary 当前支持标在类上。
@Target(ElementType.TYPE)
public @interface Primary {
}
