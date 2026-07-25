package com.example.minitomcat.container;

import com.example.minitomcat.core.Lifecycle;

/**
 * 容器层统一接口。
 *
 * <p>Tomcat 的 Container 家族包含 Engine、Host、Context、Wrapper 四层。
 * 每一层都承担不同粒度的请求定位和生命周期管理。</p>
 */
public interface Container extends Lifecycle {
    /**
     * 容器名称，便于理解组件树。
     */
    // 返回当前容器节点的名称。
    String getName();
}
