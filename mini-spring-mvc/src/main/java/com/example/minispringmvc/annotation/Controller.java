package com.example.minispringmvc.annotation;

import com.example.minispring.annotation.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * MVC 控制器注解。
 *
 * <p>Controller 是 Web 请求进入业务代码的入口。被这个注解标注的类会被 mini-spring
 * 当成 Bean 创建出来，然后 mini-spring-mvc 会扫描这些 Controller 中的请求处理方法。</p>
 *
 * <p>这里把 {@code @Controller} 标注为 {@code @Component} 的组合注解，
 * 是为了模拟 Spring MVC 的设计：Controller 既是 MVC 概念，也是 IoC 容器中的 Bean。</p>
 */
// 让 mini-spring 能把 @Controller 当作组件扫描并创建 Bean。
@Component
// 运行时保留注解，框架启动扫描和请求映射解析时才能通过反射读取。
@Retention(RetentionPolicy.RUNTIME)
// @Controller 只能标在类、接口这类类型声明上。
@Target(ElementType.TYPE)
public @interface Controller {
    /**
     * Controller Bean 名称。
     *
     * <p>如果不填写，mini-spring 会使用类名首字母小写作为 Bean 名称，
     * 例如 {@code HelloController -> helloController}。</p>
     *
     * @return Bean 名称
     */
    // value 用来对齐 Spring 的常见写法：@Controller("beanName")。
    String value() default "";
}
