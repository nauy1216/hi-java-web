package com.example.minimybatis.executor;

import com.example.minimybatis.builder.SqlSourceParser;
import com.example.minimybatis.mapping.BoundSql;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.mapping.ParameterMapping;
import com.example.minimybatis.mapping.ResultMap;
import com.example.minimybatis.mapping.ResultMapping;
import com.example.minimybatis.reflection.ReflectionUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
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
                return mapRows(resultSet, mappedStatement);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to execute query: " + mappedStatement.getStatementId(), ex);
        }
    }

    /**
     * 执行新增、修改、删除。
     *
     * @param connection JDBC 连接
     * @param mappedStatement SQL 映射
     * @param parameter SQL 参数
     * @return 影响行数
     */
    public int update(Connection connection, MappedStatement mappedStatement, Object parameter) {
        BoundSql boundSql = sqlSourceParser.parse(mappedStatement.getSql());
        try (PreparedStatement statement = prepareUpdateStatement(connection, mappedStatement, boundSql)) {
            bindParameters(statement, boundSql, parameter);
            int affectedRows = statement.executeUpdate();
            writeGeneratedKeyIfNecessary(statement, mappedStatement, parameter);
            return affectedRows;
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to execute update: " + mappedStatement.getStatementId(), ex);
        }
    }

    /**
     * 创建用于增删改的 PreparedStatement。
     *
     * @param connection JDBC 连接
     * @param mappedStatement SQL 映射
     * @param boundSql 解析后的 SQL
     * @return PreparedStatement
     * @throws SQLException 创建语句失败时抛出
     */
    private PreparedStatement prepareUpdateStatement(Connection connection,
                                                     MappedStatement mappedStatement,
                                                     BoundSql boundSql) throws SQLException {
        if (mappedStatement.isUseGeneratedKeys()) {
            if (mappedStatement.getKeyColumn() != null) {
                return connection.prepareStatement(boundSql.getSql(), new String[]{mappedStatement.getKeyColumn()});
            }
            return connection.prepareStatement(boundSql.getSql(), Statement.RETURN_GENERATED_KEYS);
        }
        return connection.prepareStatement(boundSql.getSql());
    }

    /**
     * 如果 SQL 开启了 useGeneratedKeys，则读取数据库生成的主键并写回参数对象。
     *
     * @param statement PreparedStatement
     * @param mappedStatement SQL 映射
     * @param parameter SQL 参数
     * @throws SQLException 读取生成主键失败时抛出
     */
    private void writeGeneratedKeyIfNecessary(PreparedStatement statement,
                                              MappedStatement mappedStatement,
                                              Object parameter) throws SQLException {
        if (!mappedStatement.isUseGeneratedKeys() || mappedStatement.getKeyProperty() == null || parameter == null) {
            return;
        }
        try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
            if (generatedKeys.next()) {
                Object keyValue = generatedKeys.getObject(1);
                ReflectionUtils.writePropertyByName(parameter, mappedStatement.getKeyProperty(), keyValue);
            }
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
            ParameterMapping parameterMapping = parameterMappings.get(i);
            String propertyName = parameterMapping.getPropertyName();
            Object value = ReflectionUtils.readParameterValue(parameter, propertyName);
            statement.setObject(parameterMapping.getIndex(), value);
        }
    }

    /**
     * 把 ResultSet 映射成 Java 对象列表。
     *
     * @param resultSet 查询结果集
     * @param mappedStatement SQL 映射
     * @param <T> 结果类型
     * @return Java 对象列表
     * @throws SQLException 读取结果集失败时抛出
     */
    private <T> List<T> mapRows(ResultSet resultSet, MappedStatement mappedStatement) throws SQLException {
        List<T> rows = new ArrayList<>();
        ResultSetMetaData metaData = resultSet.getMetaData();
        while (resultSet.next()) {
            Object row = ReflectionUtils.createInstance(mappedStatement.getResultType());
            writeRowProperties(resultSet, metaData, mappedStatement, row);
            rows.add(castRow(row));
        }
        return rows;
    }

    /**
     * 根据 resultMap 或默认列名规则写入一行数据。
     *
     * @param resultSet 查询结果集
     * @param metaData 结果集元数据
     * @param mappedStatement SQL 映射
     * @param row 当前行对象
     * @throws SQLException 读取字段失败时抛出
     */
    private void writeRowProperties(ResultSet resultSet,
                                    ResultSetMetaData metaData,
                                    MappedStatement mappedStatement,
                                    Object row) throws SQLException {
        ResultMap resultMap = mappedStatement.getResultMap();
        if (resultMap != null) {
            writeRowByResultMap(resultSet, resultMap, row);
            return;
        }
        writeRowByColumnLabels(resultSet, metaData, row);
    }

    /**
     * 使用 resultMap 的 column -> property 规则写入一行数据。
     *
     * @param resultSet 查询结果集
     * @param resultMap resultMap 映射
     * @param row 当前行对象
     * @throws SQLException 读取字段失败时抛出
     */
    private void writeRowByResultMap(ResultSet resultSet, ResultMap resultMap, Object row) throws SQLException {
        for (ResultMapping resultMapping : resultMap.getResultMappings()) {
            Object value = resultSet.getObject(resultMapping.getColumn());
            ReflectionUtils.writePropertyByName(row, resultMapping.getProperty(), value);
        }
    }

    /**
     * 使用默认规则写入一行数据：数据库下划线列名会映射成 Java 驼峰属性名。
     *
     * @param resultSet 查询结果集
     * @param metaData 结果集元数据
     * @param row 当前行对象
     * @throws SQLException 读取字段失败时抛出
     */
    private void writeRowByColumnLabels(ResultSet resultSet, ResultSetMetaData metaData, Object row) throws SQLException {
        for (int columnIndex = 1; columnIndex <= metaData.getColumnCount(); columnIndex++) {
            String columnLabel = metaData.getColumnLabel(columnIndex);
            Object value = resultSet.getObject(columnIndex);
            ReflectionUtils.writeProperty(row, columnLabel, value);
        }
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
