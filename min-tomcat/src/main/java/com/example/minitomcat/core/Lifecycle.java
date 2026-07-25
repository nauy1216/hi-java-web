package com.example.minitomcat.core;

/**
 * 简化版生命周期接口。
 *
 * <p>Tomcat 中大量组件都实现了 Lifecycle，例如 Server、Service、Connector、
 * Container。这样做的好处是：启动和停止逻辑可以沿着组件树统一向下传播。</p>
 */
public interface Lifecycle {
    /**
     * 启动当前组件。
     */
    // 由外层组件调用，用来启动当前组件及其内部资源。
    void start() throws Exception;

    /**
     * 停止当前组件。
     */
    // 由外层组件或关闭钩子调用，用来释放当前组件资源。
    void stop() throws Exception;

    /**
     * 当前组件是否处于运行状态。
     */
    // 返回 true 表示组件已经 start 且还没有 stop。
    boolean isRunning();
}
