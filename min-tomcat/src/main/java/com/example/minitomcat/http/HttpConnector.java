package com.example.minitomcat.http;

import com.example.minitomcat.core.LifecycleBase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 简化版 HTTP Connector。
 *
 * <p>Connector 是 Tomcat 与外部世界相连的入口，负责监听 TCP 端口、接收 Socket，
 * 然后把每个连接交给 Processor 处理。真实 Tomcat 中 Connector 还会处理协议升级、
 * keep-alive、NIO、多种协议等复杂内容。</p>
 */
public final class HttpConnector extends LifecycleBase implements Runnable {
    // 日志对象，用于记录连接接收和关闭过程中的异常。
    private static final Logger log = LoggerFactory.getLogger(HttpConnector.class);

    // Connector 要监听的 TCP 端口。
    private final int port;

    // Mapper 用来把请求路径映射到容器树中的 Wrapper(Servlet)。
    private Mapper mapper;

    // ServerSocket 是 JDK 标准库提供的 TCP 服务端套接字。
    private ServerSocket serverSocket;

    // 用线程池处理请求，避免 acceptor 线程被某个慢请求阻塞。
    private ExecutorService workers;

    // 专门接收连接的线程，职责类似 Tomcat Connector 中的 Acceptor。
    private Thread acceptorThread;

    /**
     * 创建 HTTP Connector。
     *
     * @param port 要监听的 TCP 端口
     */
    public HttpConnector(int port) {
        // 保存监听端口。
        this.port = port;
    }

    /**
     * 注入请求映射器。
     *
     * <p>Connector 自己不理解容器树，所以需要 Mapper 帮它从请求路径找到 Servlet。</p>
     *
     * @param mapper 请求路径映射器
     */
    public void setMapper(Mapper mapper) {
        // 保存请求映射器，HttpProcessor 处理请求时会用它查找 Servlet。
        this.mapper = mapper;
    }

    /**
     * 打开 ServerSocket、创建工作线程池，并启动 acceptor 线程。
     */
    @Override
    protected void startInternal() throws IOException {
        // Connector 启动前必须先设置 Mapper。
        if (mapper == null) {
            // 没有 Mapper 就无法把请求转给 Servlet。
            throw new IllegalStateException("Mapper must be set before connector starts");
        }

        // 创建并绑定端口。setReuseAddress 可以减少重启时端口短暂不可用的概率。
        serverSocket = new ServerSocket();
        // 允许端口在程序重启时更快复用。
        serverSocket.setReuseAddress(true);
        // 绑定到指定端口并开始监听连接。
        serverSocket.bind(new InetSocketAddress(port));

        // 简单固定大小线程池：学习项目足够用，不引入第三方线程框架。
        int workerCount = Math.max(4, Runtime.getRuntime().availableProcessors() * 2);
        // 创建固定大小工作线程池。
        workers = Executors.newFixedThreadPool(workerCount);

        // 启动 acceptor 线程，开始循环 accept 新连接。
        acceptorThread = new Thread(this, "min-tomcat-acceptor");
        // 启动专门接收 Socket 的线程。
        acceptorThread.start();

        // 打印启动地址，方便用户在浏览器或 curl 中访问。
        log.info("MinTomcat started on http://localhost:{}", port);
    }

    /**
     * acceptor 线程主循环。
     *
     * <p>该方法不断接收客户端连接，然后把连接交给工作线程池处理。</p>
     */
    @Override
    public void run() {
        // 只要 Connector 处于运行状态，就持续接收连接。
        while (isRunning()) {
            // accept 和 Socket 配置都可能发生 I/O 异常。
            try {
                // accept 会阻塞，直到有客户端连接进来。
                Socket socket = serverSocket.accept();

                // 给读取请求设置超时，防止客户端连接后一直不发送完整请求。
                socket.setSoTimeout(10_000);

                // 每个连接交给一个 HttpProcessor 处理。
                workers.execute(new HttpProcessor(socket, mapper));
            } catch (SocketException ex) {
                // stop 时会 close ServerSocket，此时 accept 会抛 SocketException。
                // 如果已经不在运行状态，就不需要打印错误。
                if (isRunning()) {
                    // 运行中出现 Socket 异常需要记录。
                    log.error("Socket accept failed", ex);
                }
            } catch (IOException ex) {
                // 普通 I/O 异常也只在运行中记录。
                if (isRunning()) {
                    // 记录接收连接过程中的 I/O 错误。
                    log.error("I/O error while accepting socket", ex);
                }
            }
        }
    }

    /**
     * 关闭 ServerSocket 和工作线程池。
     */
    @Override
    protected void stopInternal() throws Exception {
        // 关闭 ServerSocket 会唤醒阻塞在 accept 上的线程。
        if (serverSocket != null) {
            // 关闭服务端套接字。
            serverSocket.close();
        }

        // 优雅关闭工作线程池；超时后强制中断。
        if (workers != null) {
            // 不再接收新任务。
            workers.shutdown();
            // 最多等待 3 秒，让正在处理的请求自然结束。
            if (!workers.awaitTermination(3, TimeUnit.SECONDS)) {
                // 超时仍未结束时强制中断工作线程。
                workers.shutdownNow();
            }
        }
    }
}
