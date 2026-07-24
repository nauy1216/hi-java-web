package com.example.minitomcat.webapp;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.servlet.HttpServlet;

import java.util.List;
import java.util.Map;

/**
 * 回显请求信息的示例 Servlet。
 *
 * <p>它适合用来观察请求解析结果：请求方法、路径、query string、参数表和 body。
 * 学习 HTTP 时，可以用 curl 改不同参数，再看这里的输出变化。</p>
 */
public final class EchoServlet extends HttpServlet {
    /**
     * 处理 GET /echo 请求。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
        // GET 和 POST 都使用同一个 render 方法输出请求信息。
        render(request, response);
    }

    /**
     * 处理 POST /echo 请求。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doPost(HttpRequest request, HttpResponse response) throws Exception {
        // POST 的 form 参数会在 HttpRequestParser 中解析到 parameters。
        render(request, response);
    }

    /**
     * 把请求解析结果写入响应体。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    private void render(HttpRequest request, HttpResponse response) throws Exception {
        response.setContentType("text/plain; charset=utf-8");

        // 下面逐项输出解析后的请求对象，方便对照原始 curl 请求理解解析过程。
        response.write("method: " + request.getMethod() + "\n");
        response.write("path: " + request.getPath() + "\n");
        response.write("query: " + request.getQueryString() + "\n");
        response.write("parameters:\n");

        // 一个参数名可能对应多个值，所以 value 类型是 List<String>。
        for (Map.Entry<String, List<String>> entry : request.getParameters().entrySet()) {
            response.write("  " + entry.getKey() + " = " + entry.getValue() + "\n");
        }
        response.write("body:\n");
        response.write(request.getBody());
        response.write("\n");
    }
}
