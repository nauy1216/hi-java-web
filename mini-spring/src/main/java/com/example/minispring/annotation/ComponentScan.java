package com.example.minispring.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 组件扫描注解。
 *
 * <p>标在配置类上，用来告诉容器从哪个包开始扫描 {@code @Component}。</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ComponentScan {
    /**
     * 要扫描的基础包名。
     *
     * @return 包名
     */
    String value();
}
