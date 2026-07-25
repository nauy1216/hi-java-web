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
        // 从 query 参数中读取 key。
        String key = request.getParameter("key");
        // 从 query 参数中读取 value。
        String value = request.getParameter("value");
        // key 是必填参数。
        if (key == null || key.isBlank()) {
            // 缺少 key 时返回 400。
            response.sendError(400, "Missing required parameter: key");
            // 错误响应已经写好，结束处理。
            return;
        }
        // value 也是必填参数，但允许空字符串，所以这里只判断 null。
        if (value == null) {
            // 缺少 value 时返回 400。
            response.sendError(400, "Missing required parameter: value");
            // 错误响应已经写好，结束处理。
            return;
        }

        // 使用 try-with-resources 确保 Redis 连接自动关闭。
        try (RedisClient redis = new RedisClient()) {
            // 执行 Redis SET。
            String result = redis.set(key, value);
            // Redis 接口返回 JSON。
            response.setContentType("application/json; charset=utf-8");
            // 写入 JSON 对象开始符。
            response.write("{");
            // 写入 key 字段。
            response.write("\"key\":" + JsonUtil.quote(key) + ",");
            // 写入 value 字段。
            response.write("\"value\":" + JsonUtil.quote(value) + ",");
            // 写入 Redis 返回结果。
            response.write("\"result\":" + JsonUtil.quote(result));
            // 写入 JSON 对象结束符。
            response.write("}");
        }
    }
}
