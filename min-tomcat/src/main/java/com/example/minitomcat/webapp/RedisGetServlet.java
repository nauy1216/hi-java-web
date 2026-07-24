package com.example.minitomcat.webapp;

import com.example.minitomcat.db.JsonUtil;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.redis.RedisClient;
import com.example.minitomcat.servlet.HttpServlet;

/**
 * Redis GET 查询接口。
 *
 * <p>示例：GET /redis/get?key=name</p>
 */
public final class RedisGetServlet extends HttpServlet {
    /**
     * 根据 key 获取 Redis 字符串值。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
        String key = request.getParameter("key");
        if (key == null || key.isBlank()) {
            response.sendError(400, "Missing required parameter: key");
            return;
        }

        try (RedisClient redis = new RedisClient()) {
            String value = redis.get(key);
            response.setContentType("application/json; charset=utf-8");
            response.write("{");
            response.write("\"key\":" + JsonUtil.quote(key) + ",");
            response.write("\"exists\":" + (value != null) + ",");
            response.write("\"value\":" + JsonUtil.quote(value));
            response.write("}");
        }
    }
}
