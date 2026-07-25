package com.example.minitomcat.http;

import com.example.minitomcat.container.StandardEngine;
import com.example.minitomcat.container.StandardWrapper;

/**
 * 请求路径映射器。
 *
 * <p>真实 Tomcat 的 Mapper 会考虑 Host、Context path、Servlet pattern、
 * 欢迎页、扩展名匹配等规则。这里先保留最直观的一步：path -> Wrapper。</p>
 */
public final class Mapper {
    // Mapper 从 Engine 作为容器树入口开始查找 Host、Context、Wrapper。
    private final StandardEngine engine;

    /**
     * 创建 Mapper。
     *
     * @param engine 容器树入口，Mapper 会从这里向下查找 Wrapper
     */
    public Mapper(StandardEngine engine) {
        // 保存容器树入口。
        this.engine = engine;
    }

    /**
     * 根据请求路径找到最终处理请求的 Wrapper。
     *
     * @param path 请求路径
     * @return 匹配到的 Wrapper；没有匹配时返回 {@code null}
     */
    public StandardWrapper map(String path) {
        // 委托 Engine 从容器树中查找路径对应的 Wrapper。
        return engine.findWrapper(path);
    }
}
