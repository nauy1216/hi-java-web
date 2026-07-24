package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Bean 组件注解。
 *
 * <p>被 {@code @Component} 标注的类会被 mini-spring 扫描并注册成 BeanDefinition。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {
    /**
     * Bean 名称。
     *
     * <p>如果不填写，默认使用类名首字母小写，例如 {@code UserService -> userService}。</p>
     *
     * @return Bean 名称
     */
    String value() default "";
}
