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
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Primary {
}
