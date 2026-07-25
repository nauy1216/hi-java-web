package com.example.minitomcat.container;

import com.example.minitomcat.core.LifecycleBase;

/**
 * 简化版 Engine。
 *
 * <p>Engine 是容器树的入口。真实 Tomcat 中 Engine 下可以挂多个 Host，
 * 根据 Host 请求头选择虚拟主机。本项目只有一个默认 Host。</p>
 */
public final class StandardEngine extends LifecycleBase implements Container {
    // Engine 名称。
    private final String name;
    // 默认 Host，本项目只维护一个虚拟主机。
    private final StandardHost defaultHost;

    /**
     * 创建 Engine。
     *
     * @param name Engine 名称
     * @param defaultHost 默认虚拟主机
     */
    public StandardEngine(String name, StandardHost defaultHost) {
        // 保存 Engine 名称。
        this.name = name;
        // 保存默认 Host。
        this.defaultHost = defaultHost;
    }

    /**
     * 返回 Engine 名称。
     *
     * @return Engine 名称
     */
    @Override
    public String getName() {
        // 返回 Engine 名称。
        return name;
    }

    /**
     * 把路径查找委托给默认 Host。
     *
     * @param path 请求路径
     * @return 匹配到的 Wrapper，找不到时返回 {@code null}
     */
    public StandardWrapper findWrapper(String path) {
        // 当前只有默认 Host，所以直接委托给 defaultHost。
        return defaultHost.findWrapper(path);
    }

    /**
     * 启动默认 Host。
     */
    @Override
    protected void startInternal() throws Exception {
        // 启动默认 Host，生命周期继续向下传递。
        defaultHost.start();
    }

    /**
     * 停止默认 Host。
     */
    @Override
    protected void stopInternal() throws Exception {
        // 停止默认 Host，生命周期继续向下传递。
        defaultHost.stop();
    }
}
