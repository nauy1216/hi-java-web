package com.example.minitomcat.bootstrap;

import com.example.minitomcat.core.MiniTomcat;
import com.example.minitomcat.webapp.EchoServlet;
import com.example.minitomcat.webapp.HelloServlet;
import com.example.minitomcat.webapp.RedisGetServlet;
import com.example.minitomcat.webapp.RedisSetServlet;
import com.example.minitomcat.webapp.StudentServlet;
import com.example.minitomcat.webapp.TeacherServlet;
import com.example.minitomcat.webapp.filter.HeaderFilter;
import com.example.minitomcat.webapp.filter.LoggingFilter;
import com.example.minitomcat.webapp.listener.AppLifecycleListener;
import com.example.minitomcat.webapp.listener.RequestLogListener;

/**
 * 程序启动入口。
 *
 * <p>真实 Tomcat 里也有 Bootstrap 这一层，它负责读取配置、创建 Catalina、
 * 初始化 Server/Service/Connector/Container 等组件。这里为了学习，把配置过程
 * 直接写在 main 方法里，方便你从第一行开始追踪整个启动链路。</p>
 */
public final class Bootstrap {
    /**
     * 工具入口类不需要被实例化，所以把构造器设为 private。
     */
    private Bootstrap() {
    }

    /**
     * 应用主入口。
     *
     * @param args 命令行参数，目前支持 {@code --port 端口号}
     */
    public static void main(String[] args) throws Exception {
        // 支持通过命令行参数或环境变量指定端口，默认使用 8080。
        int port = resolvePort(args);

        // 创建一个完整的迷你 Tomcat 实例。构造器内部会组装 Server、Service、
        // Connector、Engine、Host、Context 这些核心部件。
        MiniTomcat tomcat = new MiniTomcat(port);

        // 注册 Listener。Context Listener 监听应用启动/停止，Request Listener 监听请求开始/结束。
        tomcat.addContextListener(new AppLifecycleListener());
        tomcat.addRequestListener(new RequestLogListener());

        // 注册全局 Filter。Filter 的执行顺序就是注册顺序。
        tomcat.addFilter(new LoggingFilter());
        tomcat.addFilter(new HeaderFilter());

        // 注册两个示例 Servlet。这里的 mapping 类似 web.xml 里的 url-pattern。
        tomcat.addServlet("/", "helloServlet", new HelloServlet());
        tomcat.addServlet("/echo", "echoServlet", new EchoServlet());
        tomcat.addServlet("/students", "studentServlet", new StudentServlet());
        tomcat.addServlet("/teachers", "teacherServlet", new TeacherServlet());
        tomcat.addServlet("/redis/get", "redisGetServlet", new RedisGetServlet());
        tomcat.addServlet("/redis/set", "redisSetServlet", new RedisSetServlet());

        // IDEA 或终端停止进程时，尽量优雅关闭 ServerSocket 和线程池。
        Runtime.getRuntime().addShutdownHook(new Thread(tomcat::stopQuietly, "min-tomcat-shutdown"));

        // start 负责启动各层组件；await 负责阻塞主线程，让服务器一直运行。
        tomcat.start();
        tomcat.await();
    }

    /**
     * 解析服务器监听端口。
     *
     * <p>优先级：命令行参数 {@code --port} &gt; 环境变量 {@code MIN_TOMCAT_PORT}
     * &gt; 默认端口 8080。</p>
     *
     * @param args main 方法收到的命令行参数
     * @return 最终使用的端口号
     */
    private static int resolvePort(String[] args) {
        // 命令行示例：--port 9090
        for (int i = 0; i < args.length - 1; i++) {
            if ("--port".equals(args[i])) {
                return Integer.parseInt(args[i + 1]);
            }
        }

        // 环境变量示例：MIN_TOMCAT_PORT=9090
        String envPort = System.getenv("MIN_TOMCAT_PORT");
        if (envPort != null && !envPort.isBlank()) {
            return Integer.parseInt(envPort);
        }

        return 8080;
    }
}
