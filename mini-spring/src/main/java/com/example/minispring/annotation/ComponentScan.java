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
// 运行时保留注解，ApplicationContext 启动时才能读取扫描包。
@Retention(RetentionPolicy.RUNTIME)
// @ComponentScan 只能标在配置类这种类型声明上。
@Target(ElementType.TYPE)
public @interface ComponentScan {
    /**
     * 要扫描的基础包名。
     *
     * @return 包名
     */
    // value 保存要扫描的基础包名。
    String value();
}
