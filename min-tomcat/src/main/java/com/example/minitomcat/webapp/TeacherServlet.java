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
    // 默认最多返回 100 条，避免不传 limit 时一次返回太多。
    private static final int DEFAULT_LIMIT = 100;
    // 最大允许返回 500 条，避免误传过大 limit。
    private static final int MAX_LIMIT = 500;

    /**
     * 处理老师表 GET 查询。
     *
     * @param request HTTP 请求对象
     * @param response HTTP 响应对象
     */
    @Override
    protected void doGet(HttpRequest request, HttpResponse response) throws Exception {
        // 保存 PreparedStatement 需要绑定的参数。
        List<Object> params = new ArrayList<>();
        // 使用 StringBuilder 逐步拼接 SQL 条件。
        StringBuilder sql = new StringBuilder("""
                SELECT id, teacher_no, name, gender, age, subject, phone, email, created_at, updated_at
                FROM teacher
                WHERE 1 = 1
                """);

        // 如果请求带 id 参数，就追加 id 等值查询。
        appendLongFilter(sql, params, "id", request.getParameter("id"));
        // 如果请求带 teacher_no 参数，就追加工号等值查询。
        appendStringFilter(sql, params, "teacher_no", request.getParameter("teacher_no"));
        // 如果请求带 name 参数，就追加姓名模糊查询。
        appendLikeFilter(sql, params, "name", request.getParameter("name"));
        // 如果请求带 subject 参数，就追加科目等值查询。
        appendStringFilter(sql, params, "subject", request.getParameter("subject"));
        // 固定按 id 升序排序，并限制返回条数。
        sql.append(" ORDER BY id ASC LIMIT ?");
        // 把 limit 参数加入 PreparedStatement 参数列表。
        params.add(resolveLimit(request.getParameter("limit")));

        // 查询接口返回 JSON。
        response.setContentType("application/json; charset=utf-8");
        // 执行查询并写入响应体。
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
        // try-with-resources 确保连接和语句自动关闭。
        try (Connection connection = Database.getConnection();
             // 使用 PreparedStatement 避免 SQL 注入。
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // 按顺序绑定 SQL 参数。
            bindParams(statement, params);
            // 执行查询并自动关闭结果集。
            try (ResultSet rs = statement.executeQuery()) {
                // 使用 StringBuilder 拼接 JSON 数组。
                StringBuilder json = new StringBuilder();
                // 写入数组开始符。
                json.append('[');
                // first 用来控制对象之间的逗号。
                boolean first = true;
                // 遍历结果集每一行。
                while (rs.next()) {
                    // 不是第一条记录时先追加逗号。
                    if (!first) {
                        // 分隔两个 JSON 对象。
                        json.append(',');
                    }
                    // 第一条之后都不是 first。
                    first = false;
                    // 把当前行追加成 JSON 对象。
                    appendTeacher(json, rs);
                }
                // 写入数组结束符。
                json.append(']');
                // 返回完整 JSON 字符串。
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
        // 开始拼接一个老师 JSON 对象。
        json.append('{')
                // 追加 id 数字字段。
                .append("\"id\":").append(rs.getLong("id")).append(',')
                // 追加 teacherNo 字符串字段。
                .append("\"teacherNo\":").append(JsonUtil.quote(rs.getString("teacher_no"))).append(',')
                // 追加 name 字符串字段。
                .append("\"name\":").append(JsonUtil.quote(rs.getString("name"))).append(',')
                // 追加 gender 字符串字段。
                .append("\"gender\":").append(JsonUtil.quote(rs.getString("gender"))).append(',')
                // 追加 age 数字字段，数据库 NULL 会输出 JSON null。
                .append("\"age\":").append(nullableInt(rs, "age")).append(',')
                // 追加 subject 字符串字段。
                .append("\"subject\":").append(JsonUtil.quote(rs.getString("subject"))).append(',')
                // 追加 phone 字符串字段。
                .append("\"phone\":").append(JsonUtil.quote(rs.getString("phone"))).append(',')
                // 追加 email 字符串字段。
                .append("\"email\":").append(JsonUtil.quote(rs.getString("email"))).append(',')
                // 追加 createdAt 时间字段。
                .append("\"createdAt\":").append(JsonUtil.quote(String.valueOf(rs.getTimestamp("created_at")))).append(',')
                // 追加 updatedAt 时间字段。
                .append("\"updatedAt\":").append(JsonUtil.quote(String.valueOf(rs.getTimestamp("updated_at"))))
                // 结束当前老师 JSON 对象。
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
        // 参数为空时不追加条件。
        if (value == null || value.isBlank()) {
            // 直接返回。
            return;
        }
        // 追加等值条件，占位符由 PreparedStatement 绑定。
        sql.append(" AND ").append(column).append(" = ?");
        // 把请求参数转换成 Long 后加入参数列表。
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
        // 参数为空时不追加条件。
        if (value == null || value.isBlank()) {
            // 直接返回。
            return;
        }
        // 追加字符串等值条件。
        sql.append(" AND ").append(column).append(" = ?");
        // 把字符串参数加入参数列表。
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
        // 参数为空时不追加条件。
        if (value == null || value.isBlank()) {
            // 直接返回。
            return;
        }
        // 追加 LIKE 条件。
        sql.append(" AND ").append(column).append(" LIKE ?");
        // 前后加 % 表示包含匹配。
        params.add("%" + value + "%");
    }

    /**
     * 解析 limit 参数，并限制最大返回条数。
     *
     * @param value 请求中的 limit 参数
     * @return 最终 limit 值
     */
    private int resolveLimit(String value) {
        // 没传 limit 时使用默认值。
        if (value == null || value.isBlank()) {
            // 返回默认条数。
            return DEFAULT_LIMIT;
        }
        // 把请求参数转换成整数。
        int limit = Integer.parseInt(value);
        // 小于等于 0 的 limit 没有意义，回退默认值。
        if (limit <= 0) {
            // 返回默认条数。
            return DEFAULT_LIMIT;
        }
        // 返回不超过最大值的 limit。
        return Math.min(limit, MAX_LIMIT);
    }

    /**
     * 绑定 PreparedStatement 参数。
     *
     * @param statement 预编译 SQL 语句
     * @param params 参数列表
     */
    private void bindParams(PreparedStatement statement, List<Object> params) throws Exception {
        // PreparedStatement 参数下标从 1 开始，List 下标从 0 开始。
        for (int i = 0; i < params.size(); i++) {
            // 绑定第 i 个参数到第 i + 1 个 SQL 占位符。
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
        // 先读取 int 值。
        int value = rs.getInt(column);
        // JDBC getInt 遇到 NULL 会返回 0，需要用 wasNull 判断真实是否为 NULL。
        if (rs.wasNull()) {
            // JSON 中用 null 表示数据库 NULL。
            return "null";
        }
        // 非 NULL 时返回数字字符串。
        return String.valueOf(value);
    }
}
