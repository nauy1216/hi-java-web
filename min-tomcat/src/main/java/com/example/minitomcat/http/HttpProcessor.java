package com.example.minitomcat.http;

import com.example.minitomcat.container.StandardWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

/**
 * 单个 HTTP 连接的处理器。
 *
 * <p>它的职责是：从 Socket 读取请求，解析成 HttpRequest，通过 Mapper 找到
 * Servlet Wrapper，执行业务代码，最后把 HttpResponse 写回 Socket。</p>
 */
public final class HttpProcessor implements Runnable {
    // 日志对象，用于记录单个连接处理失败。
    private static final Logger log = LoggerFactory.getLogger(HttpProcessor.class);

    // 当前客户端 Socket 连接。
    private final Socket socket;
    // 请求路径映射器，用来找到对应 Servlet。
    private final Mapper mapper;

    // Parser 是无状态工具对象，用来把字节流解析成请求对象。
    private final HttpRequestParser parser = new HttpRequestParser();

    /**
     * 创建一个连接处理器。
     *
     * @param socket 当前客户端连接
     * @param mapper 请求路径映射器
     */
    public HttpProcessor(Socket socket, Mapper mapper) {
        // 保存当前连接。
        this.socket = socket;
        // 保存请求映射器。
        this.mapper = mapper;
    }

    /**
     * 线程池调用的入口方法。
     *
     * <p>它负责打开 Socket 输入/输出流，并把实际业务交给 handle 方法。</p>
     */
    @Override
    public void run() {
        // try-with-resources 会在请求处理结束后自动关闭 Socket 和流。
        // 本项目暂不支持 HTTP keep-alive，所以一个连接只处理一个请求。
        try (Socket current = socket;
             // 打开 Socket 输入流，用于读取客户端发来的 HTTP 请求。
             InputStream input = current.getInputStream();
             // 打开 Socket 输出流，用于写回 HTTP 响应。
             OutputStream output = current.getOutputStream()) {
            // 处理一次完整 HTTP 请求。
            handle(input, output);
        } catch (IOException ex) {
            // Socket 或流处理失败时记录日志。
            log.error("Failed to process socket", ex);
        }
    }

    /**
     * 完成一次 HTTP 请求处理。
     *
     * @param input Socket 输入流，用于读取 HTTP 请求
     * @param output Socket 输出流，用于写回 HTTP 响应
     */
    private void handle(InputStream input, OutputStream output) throws IOException {
        // 每个请求都创建一个新的响应对象。
        HttpResponse response = new HttpResponse();

        // 请求处理主流程，统一在后面提交响应。
        try {
            // 1. 解析 HTTP 请求行、Header、Body、参数。
            HttpRequest request = parser.parse(input);
            // 空连接没有请求内容，不需要写响应。
            if (request == null) {
                // 客户端空连接，不需要返回响应。
                return;
            }

            // 2. 根据路径查找处理请求的 Wrapper(Servlet)。
            StandardWrapper wrapper = mapper.map(request.getPath());
            // 找不到 Wrapper 表示没有 Servlet 能处理这个路径。
            if (wrapper == null) {
                // 没有映射时返回 404，类似 Tomcat 找不到 Servlet 或静态资源。
                response.sendError(404, "No servlet mapped for " + request.getPath());
            } else {
                // 3. 调用 Servlet，业务代码会往 response 写内容。
                wrapper.service(request, response);
            }
        } catch (BadRequestException ex) {
            // 请求格式错误，例如请求行不合法、Content-Length 无效。
            response.sendError(400, ex.getMessage());
        } catch (Exception ex) {
            // 业务代码或服务器内部异常统一返回 500。
            response.sendError(500, "Internal Server Error: " + ex.getMessage());
            // 记录完整异常堆栈，方便定位服务器内部错误。
            log.error("Internal server error while processing request", ex);
        }

        // 4. 无论成功还是错误，都把响应写回客户端。
        response.commit(output);
    }
}
