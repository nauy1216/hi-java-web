package com.example.minispring.beans.factory;

/**
 * Bean 销毁回调接口。
 *
 * <p>如果一个 Bean 实现了这个接口，mini-spring 容器在 {@code close()} 关闭时，
 * 会调用它的 {@link #destroy()} 方法，让 Bean 有机会释放自己占用的资源。</p>
 *
 * <p>典型需要释放的资源包括：数据库连接、Redis 连接、Socket、线程池、打开的文件等。
 * 这些资源不应该只依赖 JVM 退出时自动回收，而应该在容器关闭时明确释放。</p>
 */
public interface DisposableBean {
    /**
     * 销毁 Bean。
     *
     * <p>这个方法由容器调用，业务代码通常不需要直接调用它。</p>
     *
     * @throws Exception 销毁过程中发生异常时抛出
     */
    // 容器关闭时会调用这个方法释放资源。
    void destroy() throws Exception;
}
