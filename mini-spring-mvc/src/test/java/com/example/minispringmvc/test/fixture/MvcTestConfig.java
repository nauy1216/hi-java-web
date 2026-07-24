package com.example.minispringmvc.test.fixture;

import com.example.minispring.annotation.ComponentScan;

/**
 * mini-spring-mvc 测试配置类。
 *
 * <p>测试代码统一扫描 {@code com.example.minispringmvc.test} 包。
 * 后续如果继续增加 binding、servlet、view 等测试 fixture，也可以被同一个配置类扫描到。</p>
 */
@ComponentScan("com.example.minispringmvc.test")
public class MvcTestConfig {
}
