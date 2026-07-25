package com.example.minitomcat.servlet;

import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;

/**
 * 简化版 HttpServlet。
 *
 * <p>它负责根据 HTTP method 分发到 doGet 或 doPost。业务 Servlet 只需要继承
 * 这个类并覆盖对应方法即可，和真实 Servlet 编程模型类似。</p>
 */
public abstract class HttpServlet implements Servlet {
    /**
     * 根据 HTTP 方法分发请求。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 子类处理 GET 或 POST 时抛出的异常
     */
    @Override
    public final void service(HttpRequest request, HttpResponse response) throws Exception {
        // service 是统一入口，具体 GET/POST 逻辑由子类方法处理。
        switch (request.getMethod()) {
            // GET 请求交给 doGet。
            case "GET" -> doGet(request, response);
            // POST 请求交给 doPost。
            case "POST" -> doPost(request, response);
            // 其他 HTTP 方法返回 405。
            default -> response.sendError(405, "Method " + request.getMethod() + " is not supported");
        }
    }

    /**
     * 处理 GET 请求。默认返回 405，子类按需覆盖。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 子类业务处理失败时抛出
     */
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
        // 子类没有覆盖 doGet 时，默认返回 405。
        response.sendError(405, "GET is not supported by this servlet");
    }

    /**
     * 处理 POST 请求。默认返回 405，子类按需覆盖。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     * @throws Exception 子类业务处理失败时抛出
     */
    protected void doPost(HttpRequest request, HttpResponse response) throws Exception {
        // 子类没有覆盖 doPost 时，默认返回 405。
        response.sendError(405, "POST is not supported by this servlet");
    }
}
