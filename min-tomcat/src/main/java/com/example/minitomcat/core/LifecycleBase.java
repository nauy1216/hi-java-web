package com.example.minitomcat.core;

/**
 * 生命周期模板类。
 *
 * <p>它把“是否已经启动”的通用判断收拢起来，子类只需要实现
 * {@link #startInternal()} 和可选的 {@link #stopInternal()}。这是一种典型的
 * 模板方法模式，真实 Tomcat 的 LifecycleBase 也使用类似思想。</p>
 */
public abstract class LifecycleBase implements Lifecycle {
    // volatile 保证 acceptor 线程等其他线程能尽快看到运行状态变化。
    private volatile boolean running;

    /**
     * 启动组件，并保证同一个组件只会启动一次。
     */
    @Override
    public final synchronized void start() throws Exception {
        // 避免重复启动同一个组件，例如重复 bind 端口。
        if (running) {
            // 已经运行时直接返回。
            return;
        }
        // 先标记运行中，让子类启动逻辑可以通过 isRunning 看到状态。
        running = true;
        try {
            // 真正的启动步骤交给子类完成。
            startInternal();
        } catch (Exception ex) {
            // 启动失败时要回滚运行状态，否则后续 stop/start 判断会出错。
            running = false;
            throw ex;
        }
    }

    /**
     * 停止组件，并保证未启动的组件不会重复执行停止逻辑。
     */
    @Override
    public final synchronized void stop() throws Exception {
        // 未启动的组件不需要停止。
        if (!running) {
            // 没有运行时直接返回。
            return;
        }
        // 先标记为停止，让循环线程可以尽快退出。
        running = false;
        // 执行子类自己的停止逻辑。
        stopInternal();
    }

    /**
     * 返回当前组件运行状态。
     *
     * @return {@code true} 表示组件已经成功启动且尚未停止
     */
    @Override
    public final boolean isRunning() {
        // 返回当前运行状态。
        return running;
    }

    /**
     * 子类实现自己的启动细节。
     */
    protected abstract void startInternal() throws Exception;

    /**
     * 子类可选择实现自己的停止细节。默认没有额外动作。
     */
    protected void stopInternal() throws Exception {
        // 默认没有停止动作，子类需要时再覆盖。
    }
}
