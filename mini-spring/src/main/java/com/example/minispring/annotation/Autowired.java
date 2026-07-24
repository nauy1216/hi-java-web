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
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Autowired {
}
