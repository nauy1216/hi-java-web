package com.example.minitomcat.core;

import com.example.minitomcat.container.StandardContext;
import com.example.minitomcat.container.StandardEngine;
import com.example.minitomcat.container.StandardHost;
import com.example.minitomcat.filter.Filter;
import com.example.minitomcat.http.HttpConnector;
import com.example.minitomcat.listener.ContextListener;
import com.example.minitomcat.listener.RequestListener;
import com.example.minitomcat.servlet.Servlet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 面向使用者的门面类。
 *
 * <p>学习 Tomcat 时，组件很多容易迷路。MiniTomcat 把内部组装过程藏起来，
 * 外部只需要关注“创建服务器、注册 Servlet、启动服务器”。</p>
 */
public final class MiniTomcat {
    // 日志对象，用于记录服务器停止失败等信息。
    private static final Logger log = LoggerFactory.getLogger(MiniTomcat.class);

    // 保存最外层 Server 组件。
    private final StandardServer server;
    // 保存当前 Web 应用 Context，后续注册 Servlet、Filter、Listener 都委托给它。
    private final StandardContext context;

    /**
     * 创建并组装一个完整的迷你 Tomcat。
     *
     * @param port HTTP Connector 要监听的端口
     */
    public MiniTomcat(int port) {
        // Server 是最外层组件，代表整个服务器进程。
        this.server = new StandardServer();

        // Context 对应一个 Web 应用。这里使用 ROOT 表示根应用。
        this.context = new StandardContext("ROOT");

        // 组件层次：Engine -> Host -> Context -> Wrapper(Servlet)。
        StandardHost host = new StandardHost("localhost", context);
        StandardEngine engine = new StandardEngine("min-tomcat", host);

        // Connector 负责网络 IO：监听端口、接收 Socket、解析 HTTP。
        HttpConnector connector = new HttpConnector(port);

        // Service 把 Connector 和 Container 组合到一起。
        StandardService service = new StandardService("Catalina", engine, connector);

        server.addService(service);
    }

    /**
     * 注册一个 Servlet 到指定 URL。
     *
     * @param mapping URL 映射，例如 {@code /} 或 {@code /echo}
     * @param name Servlet 名称，用于调试和学习容器结构
     * @param servlet 处理请求的 Servlet 实例
     */
    public void addServlet(String mapping, String name, Servlet servlet) {
        // 把 Servlet 注册到 Web 应用 Context。
        context.addServlet(mapping, name, servlet);
    }

    /**
     * 注册一个全局 Filter。
     *
     * @param filter 过滤器实例
     */
    public void addFilter(Filter filter) {
        // 把全局 Filter 注册到 Context。
        context.addFilter(filter);
    }

    /**
     * 注册一个 Context 生命周期 Listener。
     *
     * @param listener Context Listener 实例
     */
    public void addContextListener(ContextListener listener) {
        // 把应用生命周期监听器注册到 Context。
        context.addContextListener(listener);
    }

    /**
     * 注册一个 Request 请求 Listener。
     *
     * @param listener Request Listener 实例
     */
    public void addRequestListener(RequestListener listener) {
        // 把请求生命周期监听器注册到 Context。
        context.addRequestListener(listener);
    }

    /**
     * 启动整个服务器。
     *
     * @throws Exception 启动任一底层组件失败时抛出
     */
    public void start() throws Exception {
        // 启动 Server，Server 会向下启动 Service、Connector、Container。
        server.start();
    }

    /**
     * 阻塞当前线程，让服务器保持运行。
     *
     * @throws InterruptedException 当前线程被中断时抛出
     */
    public void await() throws InterruptedException {
        // 委托 Server 阻塞当前线程。
        server.await();
    }

    /**
     * 停止整个服务器。
     *
     * @throws Exception 停止任一底层组件失败时抛出
     */
    public void stop() throws Exception {
        // 停止 Server，Server 会向下停止所有 Service。
        server.stop();
    }

    /**
     * 给 ShutdownHook 使用的安静停止方法，避免 checked exception 泄漏到 lambda 外。
     */
    public void stopQuietly() {
        // ShutdownHook 不能抛出 checked exception，所以这里捕获所有停止异常。
        try {
            // 尝试正常停止服务器。
            stop();
        } catch (Exception ex) {
            // 停止失败时只记录日志，不再向外抛出。
            log.error("Failed to stop MiniTomcat quietly", ex);
        }
    }
}
