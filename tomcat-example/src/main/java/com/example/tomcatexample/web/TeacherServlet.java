package com.example.tomcatexample.web;

import com.example.tomcatexample.db.Database;
import com.example.tomcatexample.util.JsonUtil;
import com.example.tomcatexample.util.ServletResponseUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 老师查询 Servlet。
 *
 * <p>支持 GET /teachers 查询 teacher 表。可选查询参数：</p>
 *
 * <ul>
 *   <li>{@code id}：按主键精确查询</li>
 *   <li>{@code teacher_no}：按工号精确查询</li>
 *   <li>{@code name}：按姓名模糊查询</li>
 *   <li>{@code subject}：按学科精确查询</li>
 *   <li>{@code limit}：限制返回条数，默认 100，最大 500</li>
 * </ul>
 */
@WebServlet(name = "teacherServlet", urlPatterns = "/teachers")
public final class TeacherServlet extends HttpServlet {
    private static final int DEFAULT_LIMIT = 100;
    private static final int MAX_LIMIT = 500;

    /**
     * 处理 GET 请求。
     *
     * @param request Servlet 请求对象
     * @param response Servlet 响应对象
     * @throws ServletException Servlet 异常
     * @throws IOException IO 异常
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            List<Object> params = new ArrayList<>();
            StringBuilder sql = new StringBuilder("""
                    SELECT id, teacher_no, name, gender, age, subject, phone, email, created_at, updated_at
                    FROM teacher
                    WHERE 1 = 1
                    """);

            appendLongFilter(sql, params, "id", request.getParameter("id"));
            appendStringFilter(sql, params, "teacher_no", request.getParameter("teacher_no"));
            appendLikeFilter(sql, params, "name", request.getParameter("name"));
            appendStringFilter(sql, params, "subject", request.getParameter("subject"));
            sql.append(" ORDER BY id ASC LIMIT ?");
            params.add(resolveLimit(request.getParameter("limit")));

            ServletResponseUtil.writeJson(response, HttpServletResponse.SC_OK, queryTeachers(sql.toString(), params));
        } catch (Exception ex) {
            ServletResponseUtil.writeJson(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    JsonUtil.error(ex.getMessage()));
        }
    }

    /**
     * 执行老师查询并转换为 JSON 数组。
     *
     * @param sql SQL 语句
     * @param params SQL 参数
     * @return JSON 数组字符串
     * @throws Exception 查询失败时抛出
     */
    private String queryTeachers(String sql, List<Object> params) throws Exception {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindParams(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                StringBuilder json = new StringBuilder();
                json.append('[');
                boolean first = true;
                while (rs.next()) {
                    if (!first) {
                        json.append(',');
                    }
                    first = false;
                    appendTeacher(json, rs);
                }
                json.append(']');
                return json.toString();
            }
        }
    }

    /**
     * 把 ResultSet 当前行写成老师 JSON 对象。
     *
     * @param json JSON 构造器
     * @param rs 查询结果集
     * @throws Exception 读取结果集失败时抛出
     */
    private void appendTeacher(StringBuilder json, ResultSet rs) throws Exception {
        json.append('{')
                .append("\"id\":").append(rs.getLong("id")).append(',')
                .append("\"teacherNo\":").append(JsonUtil.quote(rs.getString("teacher_no"))).append(',')
                .append("\"name\":").append(JsonUtil.quote(rs.getString("name"))).append(',')
                .append("\"gender\":").append(JsonUtil.quote(rs.getString("gender"))).append(',')
                .append("\"age\":").append(nullableInt(rs, "age")).append(',')
                .append("\"subject\":").append(JsonUtil.quote(rs.getString("subject"))).append(',')
                .append("\"phone\":").append(JsonUtil.quote(rs.getString("phone"))).append(',')
                .append("\"email\":").append(JsonUtil.quote(rs.getString("email"))).append(',')
                .append("\"createdAt\":").append(JsonUtil.quote(String.valueOf(rs.getTimestamp("created_at")))).append(',')
                .append("\"updatedAt\":").append(JsonUtil.quote(String.valueOf(rs.getTimestamp("updated_at"))))
                .append('}');
    }

    /**
     * 追加 long 等值过滤条件。
     *
     * @param sql SQL 构造器
     * @param params 参数列表
     * @param column 列名
     * @param value 请求参数值
     */
    private void appendLongFilter(StringBuilder sql, List<Object> params, String column, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        sql.append(" AND ").append(column).append(" = ?");
        params.add(Long.parseLong(value));
    }

    /**
     * 追加字符串等值过滤条件。
     *
     * @param sql SQL 构造器
     * @param params 参数列表
     * @param column 列名
     * @param value 请求参数值
     */
    private void appendStringFilter(StringBuilder sql, List<Object> params, String column, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        sql.append(" AND ").append(column).append(" = ?");
        params.add(value);
    }

    /**
     * 追加 LIKE 模糊查询条件。
     *
     * @param sql SQL 构造器
     * @param params 参数列表
     * @param column 列名
     * @param value 请求参数值
     */
    private void appendLikeFilter(StringBuilder sql, List<Object> params, String column, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        sql.append(" AND ").append(column).append(" LIKE ?");
        params.add("%" + value + "%");
    }

    /**
     * 解析 limit 参数。
     *
     * @param value limit 参数值
     * @return 限制条数
     */
    private int resolveLimit(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_LIMIT;
        }
        int limit = Integer.parseInt(value);
        if (limit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }

    /**
     * 绑定 PreparedStatement 参数。
     *
     * @param statement PreparedStatement
     * @param params 参数列表
     * @throws Exception 绑定失败时抛出
     */
    private void bindParams(PreparedStatement statement, List<Object> params) throws Exception {
        for (int i = 0; i < params.size(); i++) {
            statement.setObject(i + 1, params.get(i));
        }
    }

    /**
     * 读取可为空的 int 字段，输出 JSON 数字或 null。
     *
     * @param rs 查询结果集
     * @param column 列名
     * @return JSON 字段值
     * @throws Exception 读取失败时抛出
     */
    private String nullableInt(ResultSet rs, String column) throws Exception {
        int value = rs.getInt(column);
        if (rs.wasNull()) {
            return "null";
        }
        return String.valueOf(value);
    }
}
