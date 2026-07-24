package com.example.minispring.test.service;

import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.Log;

/**
 * 默认问候服务。
 *
 * <p>{@code @Log} 标在方法上后，容器会在 Bean 初始化后为它创建 JDK 动态代理。
 * 从容器按 {@code GreetingService} 接口获取 Bean，再调用 {@link #greet(String)}，
 * 就会先进入代理对象，再由代理对象调用这个真实方法。</p>
 */
@Component
public class DefaultGreetingService implements GreetingService {
    /**
     * 生成问候语，并演示 {@code @Log} 方法级增强。
     *
     * @param name 名称
     * @return 问候语
     */
    @Override
    @Log
    public String greet(String name) {
        return "Hello " + name;
    }
}
