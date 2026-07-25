package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 字段依赖注入注解。
 *
 * <p>mini-spring 启动时会扫描 Bean 中标注了 {@code @Autowired} 的字段，
 * 然后从容器中找到对应类型的 Bean，并通过反射注入进去。</p>
 */
// 运行时保留注解，容器做字段注入时才能通过反射读取。
@Retention(RetentionPolicy.RUNTIME)
// @Autowired 当前只支持标在字段上。
@Target(ElementType.FIELD)
public @interface Autowired {
}
