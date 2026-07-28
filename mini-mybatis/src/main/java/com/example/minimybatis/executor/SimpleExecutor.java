package com.example.minimybatis.executor;

import com.example.minimybatis.builder.SqlSourceParser;
import com.example.minimybatis.mapping.BoundSql;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.mapping.ParameterMapping;
import com.example.minimybatis.reflection.ReflectionUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 简单 SQL 执行器。
 */
public class SimpleExecutor {
    /**
     * SQL 占位符解析器。
     */
    private final SqlSourceParser sqlSourceParser = new SqlSourceParser();

    /**
     * 执行查询。
     *
     * @param connection JDBC 连接
     * @param mappedStatement SQL 映射
     * @param parameter SQL 参数
     * @param <T> 结果类型
     * @return 查询结果列表
     */
    public <T> List<T> query(Connection connection, MappedStatement mappedStatement, Object parameter) {
        BoundSql boundSql = sqlSourceParser.parse(mappedStatement.getSql());
        try (PreparedStatement statement = connection.prepareStatement(boundSql.getSql())) {
            bindParameters(statement, boundSql, parameter);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapRows(resultSet, mappedStatement.getResultType());
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to execute query: " + mappedStatement.getStatementId(), ex);
        }
    }

    /**
     * 绑定 PreparedStatement 参数。
     *
     * @param statement PreparedStatement
     * @param boundSql 解析后的 SQL
     * @param parameter 用户传入参数
     * @throws SQLException 参数绑定失败时抛出
     */
    private void bindParameters(PreparedStatement statement, BoundSql boundSql, Object parameter) throws SQLException {
        List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
        for (int i = 0; i < parameterMappings.size(); i++) {
            String propertyName = parameterMappings.get(i).getPropertyName();
            Object value = ReflectionUtils.readParameterValue(parameter, propertyName);
            statement.setObject(i + 1, value);
        }
    }

    /**
     * 把 ResultSet 映射成 Java 对象列表。
     *
     * @param resultSet 查询结果集
     * @param resultType 结果类型
     * @param <T> 结果类型
     * @return Java 对象列表
     * @throws SQLException 读取结果集失败时抛出
     */
    private <T> List<T> mapRows(ResultSet resultSet, Class<?> resultType) throws SQLException {
        List<T> rows = new ArrayList<>();
        ResultSetMetaData metaData = resultSet.getMetaData();
        while (resultSet.next()) {
            Object row = ReflectionUtils.createInstance(resultType);
            for (int columnIndex = 1; columnIndex <= metaData.getColumnCount(); columnIndex++) {
                String columnLabel = metaData.getColumnLabel(columnIndex);
                Object value = resultSet.getObject(columnIndex);
                ReflectionUtils.writeProperty(row, columnLabel, value);
            }
            rows.add(castRow(row));
        }
        return rows;
    }

    /**
     * 把 Object 类型的行对象转换成泛型 T。
     *
     * @param row 行对象
     * @param <T> 结果类型
     * @return 转换后的行对象
     */
    @SuppressWarnings("unchecked")
    private <T> T castRow(Object row) {
        return (T) row;
    }
}
