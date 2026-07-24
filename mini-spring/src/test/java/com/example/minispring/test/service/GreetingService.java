package com.example.minispring.test.service;

/**
 * 问候服务接口。
 *
 * <p>AOP 简化版使用 JDK 动态代理。JDK 动态代理要求目标对象必须实现接口，
 * 所以这里专门定义一个接口来演示从容器拿到的 Bean 会变成代理对象。</p>
 */
public interface GreetingService {
    /**
     * 生成问候语。
     *
     * @param name 名称
     * @return 问候语
     */
    String greet(String name);
}
