package com.example.minitomcat.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * 简化版 Server。
 *
 * <p>Server 位于最外层，负责管理所有 Service，并提供 await 能力让主线程阻塞。
 * 如果没有 await，main 方法执行完后 JVM 可能直接退出。</p>
 */
public final class StandardServer extends LifecycleBase {
    // 保存当前 Server 管理的所有 Service。
    private final List<Service> services = new ArrayList<>();

    // CountDownLatch 用来模拟 Tomcat Server.await() 的阻塞效果。
    private final CountDownLatch awaitLatch = new CountDownLatch(1);

    /**
     * 注册一个 Service 到当前 Server。
     *
     * @param service 要被 Server 管理的服务组件
     */
    public void addService(Service service) {
        // 把 Service 加入 Server 管理列表。
        services.add(service);
    }

    /**
     * 阻塞主线程，直到 stopInternal 中 countDown。
     *
     * @throws InterruptedException 当前线程被中断时抛出
     */
    public void await() throws InterruptedException {
        // 阻塞直到 stopInternal 调用 countDown。
        awaitLatch.await();
    }

    /**
     * 启动当前 Server 持有的所有 Service。
     */
    @Override
    protected void startInternal() throws Exception {
        // 从外到内启动：Server 启动每个 Service。
        for (Service service : services) {
            // 启动单个 Service。
            service.start();
        }
    }

    /**
     * 按反向顺序停止所有 Service，并释放 await 阻塞。
     */
    @Override
    protected void stopInternal() throws Exception {
        // 停止时通常按启动的反方向关闭，减少依赖还没停止就被释放的问题。
        List<Service> reversed = new ArrayList<>(services);
        // 把 Service 顺序反转。
        Collections.reverse(reversed);
        // 按反向顺序停止 Service。
        for (Service service : reversed) {
            // 停止单个 Service。
            service.stop();
        }
        // 释放 await 阻塞，让主线程可以结束。
        awaitLatch.countDown();
    }
}
