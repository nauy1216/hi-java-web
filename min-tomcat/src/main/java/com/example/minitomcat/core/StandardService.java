package com.example.minitomcat.core;

import com.example.minitomcat.container.StandardEngine;
import com.example.minitomcat.http.HttpConnector;
import com.example.minitomcat.http.Mapper;

/**
 * 简化版 Service 实现。
 *
 * <p>它持有一个 Engine 和一个 Connector。请求从 Connector 进入后，通过 Mapper
 * 找到 Engine 下对应的 Wrapper(Servlet)。</p>
 */
public final class StandardService extends LifecycleBase implements Service {
    private final String name;
    private final StandardEngine engine;
    private final HttpConnector connector;

    /**
     * 创建 Service，并把 Connector 与 Engine 通过 Mapper 连接起来。
     *
     * @param name Service 名称
     * @param engine 负责容器路由的 Engine
     * @param connector 负责网络连接的 Connector
     */
    public StandardService(String name, StandardEngine engine, HttpConnector connector) {
        this.name = name;
        this.engine = engine;
        this.connector = connector;

        // Mapper 需要知道容器树，才能根据请求路径找到最终处理请求的 Wrapper。
        this.connector.setMapper(new Mapper(engine));
    }

    /**
     * 返回 Service 名称。
     *
     * @return 当前 Service 的名称
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * 启动 Service 下的容器和网络连接器。
     */
    @Override
    protected void startInternal() throws Exception {
        // 先启动容器，再启动网络监听。这样请求到达时 Servlet 已经可用。
        engine.start();
        connector.start();
    }

    /**
     * 停止 Service 下的网络连接器和容器。
     */
    @Override
    protected void stopInternal() throws Exception {
        // 先关闭网络入口，防止继续接收新请求，再关闭容器。
        connector.stop();
        engine.stop();
    }
}
