package com.example.minispring.test.service;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;

/**
 * 循环依赖测试 Bean A。
 *
 * <p>它通过字段注入依赖 {@link CircularBService}。
 * 同时 {@code CircularBService} 又会依赖它，用来演示 singleton 字段注入循环依赖。</p>
 */
@Component
public class CircularAService {
    @Autowired
    private CircularBService circularBService;

    /**
     * 获取 A 的名称。
     *
     * @return 名称
     */
    public String name() {
        return "A";
    }

    /**
     * 通过 B 再访问回 A。
     *
     * @return 调用链文本
     */
    public String callBThenBackToA() {
        return name() + "->" + circularBService.name() + "->" + circularBService.getCircularAService().name();
    }

    /**
     * 获取注入的 B。
     *
     * @return CircularBService
     */
    public CircularBService getCircularBService() {
        return circularBService;
    }
}
