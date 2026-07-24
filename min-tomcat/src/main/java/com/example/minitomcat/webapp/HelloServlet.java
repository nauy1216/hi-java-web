package com.example.minitomcat.webapp;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.servlet.HttpServlet;

/**
 * 根路径示例 Servlet。
 *
 * <p>访问 http://localhost:8080/ 时会执行这里，用最简单的文本响应说明服务器
 * 已经跑起来，并提示可以继续测试 /echo。</p>
 */
public final class HelloServlet extends HttpServlet {
    /**
     * 处理根路径 GET 请求，返回欢迎文本和测试提示。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
        // 明确告诉浏览器/客户端响应内容是 UTF-8 文本。
        response.setContentType("text/plain; charset=utf-8");

        // 写入响应体。HttpResponse 会在 commit 时统一计算 Content-Length。
        response.write("Hello from MinTomcat\n");
        response.write("Try GET  /echo?name=codex\n");
        response.write("Try POST /echo with form body: name=codex&lang=java\n");
    }

    /**
     * 处理根路径 POST 请求。
     *
     * <p>为了让学习者更容易测试，这里直接复用 GET 响应。</p>
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doPost(HttpRequest request, HttpResponse response) throws Exception {
        // 根路径 POST 和 GET 返回相同内容，便于手动测试。
        doGet(request, response);
    }
}
