package com.example.minitomcat.container;

import com.example.minitomcat.core.LifecycleBase;

/**
 * 简化版 Host，代表一个虚拟主机。
 *
 * <p>真实 Tomcat 可根据域名在多个 Host 间路由。这里固定为 localhost，
 * 并且只挂载一个 ROOT Context。</p>
 */
public final class StandardHost extends LifecycleBase implements Container {
    // Host 名称，当前固定为 localhost。
    private final String name;
    // Host 下挂载的 Web 应用 Context。
    private final StandardContext context;

    /**
     * 创建 Host。
     *
     * @param name 虚拟主机名称，例如 localhost
     * @param context 挂载在该 Host 下的 Web 应用
     */
    public StandardHost(String name, StandardContext context) {
        // 保存 Host 名称。
        this.name = name;
        // 保存当前 Host 下的 Context。
        this.context = context;
    }

    /**
     * 返回 Host 名称。
     *
     * @return Host 名称
     */
    @Override
    public String getName() {
        // 返回 Host 名称。
        return name;
    }

    /**
     * 把路径查找委托给 Web 应用 Context。
     *
     * @param path 请求路径
     * @return 匹配到的 Wrapper，找不到时返回 {@code null}
     */
    public StandardWrapper findWrapper(String path) {
        // 当前只有一个 ROOT Context，所以直接委托给 context。
        return context.findWrapper(path);
    }

    /**
     * 启动 Host 下挂载的 Context。
     */
    @Override
    protected void startInternal() throws Exception {
        // Host 启动时启动它下面的 Context。
        context.start();
    }

    /**
     * 停止 Host 下挂载的 Context。
     */
    @Override
    protected void stopInternal() throws Exception {
        // Host 停止时停止它下面的 Context。
        context.stop();
    }
}
