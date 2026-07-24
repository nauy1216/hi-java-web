package com.example.minispring.test.service;

import com.example.minispring.annotation.Component;
import com.example.minispring.beans.factory.DisposableBean;

/**
 * 演示 DisposableBean 的资源类。
 *
 * <p>真实项目里，这类 Bean 可能持有数据库连接、Redis 连接或线程池。
 * 这里不用真的创建外部资源，只用一个 boolean 字段记录 destroy 是否被调用，
 * 这样测试可以稳定验证容器关闭流程。</p>
 */
@Component
public class ResourceHolder implements DisposableBean {
    private boolean destroyed;

    /**
     * 容器关闭时调用的销毁方法。
     */
    @Override
    public void destroy() {
        destroyed = true;
        System.out.println("[test] ResourceHolder DisposableBean.destroy");
    }

    /**
     * 判断资源是否已经被销毁。
     *
     * @return 已销毁返回 true
     */
    public boolean isDestroyed() {
        return destroyed;
    }
}
