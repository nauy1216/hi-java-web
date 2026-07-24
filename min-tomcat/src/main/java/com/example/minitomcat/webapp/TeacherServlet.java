package com.example.minitomcat.webapp;

import com.example.minitomcat.db.Database;
import com.example.minitomcat.db.JsonUtil;
import com.example.minitomcat.http.HttpRequest;
import com.example.minitomcat.http.HttpResponse;
import com.example.minitomcat.servlet.HttpServlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 老师单表查询接口。
 *
 * <p>支持 GET /teachers 查询老师表。可选参数：{@code id}、{@code teacher_no}、
 * {@code name}、{@code subject}、{@code limit}。</p>
 */
public final class TeacherServlet extends HttpServlet {
    private static final int DEFAULT_LIMIT = 100;
    private static final int MAX_LIMIT = 500;

    /**
     * 处理老师表 GET 查询。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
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

        response.setContentType("application/json; charset=utf-8");
        response.write(queryTeachers(sql.toString(), params));
    }

    /**
     * 执行老师查询并转换为 JSON。
     *
     * @param sql SQL 语句
     * @param params PreparedStatement 参数列表
     * @return JSON 数组字符串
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
     * 把当前 ResultSet 行追加为一个老师 JSON 对象。
     *
     * @param json JSON 字符串构造器
     * @param rs 查询结果集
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
     * 追加 long 类型等值过滤条件。
     *
     * @param sql SQL 构造器
     * @param params 参数列表
     * @param column 数据库列名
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
     * @param column 数据库列名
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
     * @param column 数据库列名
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
     * 解析 limit 参数，并限制最大返回条数。
     *
     * @param value 请求中的 limit 参数
     * @return 最终 limit 值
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
     * @param statement 预编译 SQL 语句
     * @param params 参数列表
     */
    private void bindParams(PreparedStatement statement, List<Object> params) throws Exception {
        for (int i = 0; i < params.size(); i++) {
            statement.setObject(i + 1, params.get(i));
        }
    }

    /**
     * 读取可为空的 int 字段。
     *
     * @param rs 查询结果集
     * @param column 列名
     * @return JSON 中的数字或 null
     */
    private String nullableInt(ResultSet rs, String column) throws Exception {
        int value = rs.getInt(column);
        if (rs.wasNull()) {
            return "null";
        }
        return String.valueOf(value);
    }
}
