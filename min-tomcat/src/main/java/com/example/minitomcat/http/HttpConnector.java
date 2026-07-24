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
    private static final Logger log = LoggerFactory.getLogger(HttpConnector.class);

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
        this.mapper = mapper;
    }

    /**
     * 打开 ServerSocket、创建工作线程池，并启动 acceptor 线程。
     */
    @Override
    protected void startInternal() throws IOException {
        if (mapper == null) {
            throw new IllegalStateException("Mapper must be set before connector starts");
        }

        // 创建并绑定端口。setReuseAddress 可以减少重启时端口短暂不可用的概率。
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(port));

        // 简单固定大小线程池：学习项目足够用，不引入第三方线程框架。
        int workerCount = Math.max(4, Runtime.getRuntime().availableProcessors() * 2);
        workers = Executors.newFixedThreadPool(workerCount);

        // 启动 acceptor 线程，开始循环 accept 新连接。
        acceptorThread = new Thread(this, "min-tomcat-acceptor");
        acceptorThread.start();

        log.info("MinTomcat started on http://localhost:{}", port);
    }

    /**
     * acceptor 线程主循环。
     *
     * <p>该方法不断接收客户端连接，然后把连接交给工作线程池处理。</p>
     */
    @Override
    public void run() {
        while (isRunning()) {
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
                    log.error("Socket accept failed", ex);
                }
            } catch (IOException ex) {
                if (isRunning()) {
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
            serverSocket.close();
        }

        // 优雅关闭工作线程池；超时后强制中断。
        if (workers != null) {
            workers.shutdown();
            if (!workers.awaitTermination(3, TimeUnit.SECONDS)) {
                workers.shutdownNow();
            }
        }
    }
}
