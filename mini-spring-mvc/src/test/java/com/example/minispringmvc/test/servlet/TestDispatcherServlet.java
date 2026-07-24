package com.example.minispringmvc.test.servlet;

import com.example.minispring.context.ApplicationContext;
import com.example.minispringmvc.servlet.DispatcherServlet;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 测试用 DispatcherServlet。
 *
 * <p>HttpServlet 的 service 方法是 protected，单元测试不能直接调用。
 * 这个子类只把 service 暴露成 public 方法，不改变任何框架行为。</p>
 */
final class TestDispatcherServlet extends DispatcherServlet {
    /**
     * 初始化测试 Servlet。
     *
     * @param applicationContext mini-spring 容器
     * @param basePackage Controller 扫描包
     */
    void initForTest(ApplicationContext applicationContext, String basePackage) {
        init(applicationContext, basePackage);
    }

    /**
     * 公开调用父类 service。
     *
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写响应失败时抛出
     */
    void doService(HttpServletRequest request, HttpServletResponse response) throws IOException {
        service(request, response);
    }
}
