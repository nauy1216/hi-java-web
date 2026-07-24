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
    private static final Logger log = LoggerFactory.getLogger(HttpProcessor.class);

    private final Socket socket;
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
        this.socket = socket;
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
             InputStream input = current.getInputStream();
             OutputStream output = current.getOutputStream()) {
            handle(input, output);
        } catch (IOException ex) {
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
        HttpResponse response = new HttpResponse();

        try {
            // 1. 解析 HTTP 请求行、Header、Body、参数。
            HttpRequest request = parser.parse(input);
            if (request == null) {
                // 客户端空连接，不需要返回响应。
                return;
            }

            // 2. 根据路径查找处理请求的 Wrapper(Servlet)。
            StandardWrapper wrapper = mapper.map(request.getPath());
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
            log.error("Internal server error while processing request", ex);
        }

        // 4. 无论成功还是错误，都把响应写回客户端。
        response.commit(output);
    }
}
