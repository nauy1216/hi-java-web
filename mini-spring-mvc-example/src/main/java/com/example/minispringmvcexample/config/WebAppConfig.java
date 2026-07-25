package com.example.minispringmvcexample.config;

import com.example.minispring.annotation.ComponentScan;
import com.example.minispring.annotation.Configuration;

/**
 * Web 应用配置类。
 *
 * <p>标准 Spring MVC 项目里通常会有一个配置类，例如 {@code WebMvcConfig} 或 {@code AppConfig}。
 * 在当前学习项目中，它的核心作用是告诉 mini-spring 从哪个包开始扫描 Bean。</p>
 */
// 告诉 mini-spring：这是一个配置类，可以作为启动 ApplicationContext 的入口。
@Configuration
// 告诉 mini-spring：从该包开始扫描 Controller、Service、Repository 等 Bean。
@ComponentScan("com.example.minispringmvcexample")
// WebAppConfig 本身不写业务代码，只承载应用启动时需要读取的配置注解。
public class WebAppConfig {
}
