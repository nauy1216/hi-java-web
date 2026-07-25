package com.example.minitomcat.core;

/**
 * Service 是 Connector 和 Container 之间的桥。
 *
 * <p>真实 Tomcat 中一个 Server 可以有多个 Service；一个 Service 通常包含多个
 * Connector 和一个 Engine。本项目为了简单，只保留一个 Connector 加一个 Engine。</p>
 */
public interface Service extends Lifecycle {
    /**
     * Service 名称，便于日志和调试。
     */
    // 返回当前 Service 名称。
    String getName();
}
