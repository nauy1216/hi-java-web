package com.example.tomcatexample.util;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet 响应工具。
 */
public final class ServletResponseUtil {
    /**
     * 工具类不需要实例化。
     */
    private ServletResponseUtil() {
    }

    /**
     * 写 JSON 响应。
     *
     * @param response Servlet 响应对象
     * @param status HTTP 状态码
     * @param body JSON 响应体
     * @throws IOException 写响应失败时抛出
     */
    public static void writeJson(HttpServletResponse response, int status, String body) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write(body);
    }
}
