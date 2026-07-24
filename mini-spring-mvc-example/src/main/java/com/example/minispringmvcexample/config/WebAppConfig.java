package com.example.minispringmvcexample.config;

import com.example.minispring.annotation.ComponentScan;
import com.example.minispring.annotation.Configuration;

/**
 * Web 应用配置类。
 *
 * <p>标准 Spring MVC 项目里通常会有一个配置类，例如 {@code WebMvcConfig} 或 {@code AppConfig}。
 * 在当前学习项目中，它的核心作用是告诉 mini-spring 从哪个包开始扫描 Bean。</p>
 */
@Configuration
@ComponentScan("com.example.minispringmvcexample")
public class WebAppConfig {
}
