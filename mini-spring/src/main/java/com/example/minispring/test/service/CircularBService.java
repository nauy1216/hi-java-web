package com.example.minispring.test.service;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;

/**
 * 循环依赖测试 Bean B。
 *
 * <p>它通过字段注入依赖 {@link CircularAService}，
 * 和 {@code CircularAService} 形成 A -> B -> A 的依赖关系。</p>
 */
@Component
public class CircularBService {
    @Autowired
    private CircularAService circularAService;

    /**
     * 获取 B 的名称。
     *
     * @return 名称
     */
    public String name() {
        return "B";
    }

    /**
     * 获取注入的 A。
     *
     * @return CircularAService
     */
    public CircularAService getCircularAService() {
        return circularAService;
    }
}
