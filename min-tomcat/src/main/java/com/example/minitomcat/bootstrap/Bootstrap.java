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
        // 私有构造器防止外部创建 Bootstrap 对象。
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
        // 注册请求级监听器，用来观察每个请求的开始和结束。
        tomcat.addRequestListener(new RequestLogListener());

        // 注册全局 Filter。Filter 的执行顺序就是注册顺序。
        tomcat.addFilter(new LoggingFilter());
        // HeaderFilter 会给响应统一添加学习用响应头。
        tomcat.addFilter(new HeaderFilter());

        // 注册两个示例 Servlet。这里的 mapping 类似 web.xml 里的 url-pattern。
        tomcat.addServlet("/", "helloServlet", new HelloServlet());
        // /echo 用于测试 GET/POST 参数回显。
        tomcat.addServlet("/echo", "echoServlet", new EchoServlet());
        // /students 用于通过原生 JDBC 查询学生表。
        tomcat.addServlet("/students", "studentServlet", new StudentServlet());
        // /teachers 用于通过原生 JDBC 查询老师表。
        tomcat.addServlet("/teachers", "teacherServlet", new TeacherServlet());
        // /redis/get 用于通过原生 Socket Redis 协议读取 key。
        tomcat.addServlet("/redis/get", "redisGetServlet", new RedisGetServlet());
        // /redis/set 用于通过原生 Socket Redis 协议设置 key。
        tomcat.addServlet("/redis/set", "redisSetServlet", new RedisSetServlet());

        // IDEA 或终端停止进程时，尽量优雅关闭 ServerSocket 和线程池。
        Runtime.getRuntime().addShutdownHook(new Thread(tomcat::stopQuietly, "min-tomcat-shutdown"));

        // start 负责启动各层组件；await 负责阻塞主线程，让服务器一直运行。
        tomcat.start();
        // 阻塞主线程，避免 main 方法结束导致进程退出。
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
            // 找到 --port 参数时，读取它后面的一个值作为端口号。
            if ("--port".equals(args[i])) {
                // 把字符串端口转换成 int。
                return Integer.parseInt(args[i + 1]);
            }
        }

        // 环境变量示例：MIN_TOMCAT_PORT=9090
        String envPort = System.getenv("MIN_TOMCAT_PORT");
        // 环境变量存在且不是空白时使用它。
        if (envPort != null && !envPort.isBlank()) {
            // 把环境变量中的端口字符串转换成 int。
            return Integer.parseInt(envPort);
        }

        // 命令行和环境变量都没配置时使用默认端口 8080。
        return 8080;
    }
}
