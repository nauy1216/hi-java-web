package com.example.minispring.test.config;

import com.example.minispring.annotation.ComponentScan;

/**
 * mini-spring 测试配置类。
 *
 * <p>这个类演示 {@code @ComponentScan} 的用法：容器会扫描
 * {@code com.example.minispring.test} 包下面的所有 {@code @Component}。</p>
 */
@ComponentScan("com.example.minispring.test")
public class AppConfig {
}
