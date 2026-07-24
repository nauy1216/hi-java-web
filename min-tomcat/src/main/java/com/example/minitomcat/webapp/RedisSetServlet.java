package com.example.minitomcat.webapp;

import com.example.minitomcat.db.JsonUtil;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.redis.RedisClient;
import com.example.minitomcat.servlet.HttpServlet;

/**
 * Redis SET 写入接口。
 *
 * <p>示例：GET /redis/set?key=name&amp;value=codex</p>
 */
public final class RedisSetServlet extends HttpServlet {
    /**
     * 根据 key 和 value 设置 Redis 字符串值。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
        String key = request.getParameter("key");
        String value = request.getParameter("value");
        if (key == null || key.isBlank()) {
            response.sendError(400, "Missing required parameter: key");
            return;
        }
        if (value == null) {
            response.sendError(400, "Missing required parameter: value");
            return;
        }

        try (RedisClient redis = new RedisClient()) {
            String result = redis.set(key, value);
            response.setContentType("application/json; charset=utf-8");
            response.write("{");
            response.write("\"key\":" + JsonUtil.quote(key) + ",");
            response.write("\"value\":" + JsonUtil.quote(value) + ",");
            response.write("\"result\":" + JsonUtil.quote(result));
            response.write("}");
        }
    }
}
