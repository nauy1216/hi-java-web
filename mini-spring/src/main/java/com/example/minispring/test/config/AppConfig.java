package com.example.minispring.test.config;

import com.example.minispring.annotation.ComponentScan;

/**
 * mini-spring 测试配置类。
 *
 * <p>这个类演示 {@code @ComponentScan} 的用法：容器会扫描
 * {@code com.example.minispring} 包下面的所有 {@code @Component}。</p>
 *
 * <p>这里扫描根包，是为了同时扫描测试用 Bean 和 mini-spring 内置的 AOP BeanPostProcessor。</p>
 */
@ComponentScan("com.example.minispring")
public class AppConfig {
}
