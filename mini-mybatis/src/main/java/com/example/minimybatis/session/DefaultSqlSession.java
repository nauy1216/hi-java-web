package com.example.minimybatis.session;

import com.example.minimybatis.binding.MapperProxy;
import com.example.minimybatis.executor.SimpleExecutor;
import com.example.minimybatis.mapping.Configuration;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.mapping.SqlCommandType;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * 默认 SqlSession 实现。
 */
public class DefaultSqlSession implements SqlSession {
    /**
     * 全局配置。
     */
    private final Configuration configuration;

    /**
     * SQL 执行器。
     */
    private final SimpleExecutor executor;

    /**
     * 当前会话持有的 JDBC 连接。
     */
    private final Connection connection;

    /**
     * 当前会话是否自动提交事务。
     */
    private final boolean autoCommit;

    /**
     * 创建默认 SqlSession。
     *
     * @param configuration 全局配置
     * @param autoCommit 是否自动提交
     */
    public DefaultSqlSession(Configuration configuration, boolean autoCommit) {
        this.configuration = configuration;
        this.autoCommit = autoCommit;
        this.connection = openConnection(configuration, autoCommit);
        this.executor = new SimpleExecutor();
    }

    /**
     * 查询单条记录。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @param <T> 返回值类型
     * @return 查询结果，查不到返回 null
     */
    @Override
    public <T> T selectOne(String statementId, Object parameter) {
        List<T> list = selectList(statementId, parameter);
        if (list.isEmpty()) {
            return null;
        }
        if (list.size() > 1) {
            throw new IllegalStateException("Expected one result or null, but found " + list.size() + ": " + statementId);
        }
        return list.get(0);
    }

    /**
     * 查询多条记录。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @param <T> 列表元素类型
     * @return 查询结果列表
     */
    @Override
    public <T> List<T> selectList(String statementId, Object parameter) {
        MappedStatement mappedStatement = configuration.getMappedStatement(statementId);
        assertSqlCommandType(mappedStatement, SqlCommandType.SELECT);
        return executor.query(connection, mappedStatement, parameter);
    }

    /**
     * 执行新增语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @return 影响行数
     */
    @Override
    public int insert(String statementId, Object parameter) {
        return executeUpdate(statementId, parameter, SqlCommandType.INSERT);
    }

    /**
     * 执行修改语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @return 影响行数
     */
    @Override
    public int update(String statementId, Object parameter) {
        return executeUpdate(statementId, parameter, SqlCommandType.UPDATE);
    }

    /**
     * 执行删除语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @return 影响行数
     */
    @Override
    public int delete(String statementId, Object parameter) {
        return executeUpdate(statementId, parameter, SqlCommandType.DELETE);
    }

    /**
     * 获取 Mapper 接口代理对象。
     *
     * @param mapperType Mapper 接口类型
     * @param <T> Mapper 接口类型
     * @return Mapper 代理对象
     */
    @Override
    public <T> T getMapper(Class<T> mapperType) {
        if (!mapperType.isInterface()) {
            throw new IllegalArgumentException("Mapper type must be an interface: " + mapperType.getName());
        }
        Object proxy = Proxy.newProxyInstance(
                mapperType.getClassLoader(),
                new Class<?>[]{mapperType},
                new MapperProxy<>(this, mapperType)
        );
        return mapperType.cast(proxy);
    }

    /**
     * 提交当前事务。
     */
    @Override
    public void commit() {
        try {
            connection.commit();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to commit transaction", ex);
        }
    }

    /**
     * 回滚当前事务。
     */
    @Override
    public void rollback() {
        try {
            connection.rollback();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to rollback transaction", ex);
        }
    }

    /**
     * 获取当前 SqlSession 使用的全局配置。
     *
     * @return 全局配置
     */
    @Override
    public Configuration getConfiguration() {
        return configuration;
    }

    /**
     * 关闭当前会话持有的 JDBC 连接。
     */
    @Override
    public void close() {
        try {
            if (!autoCommit) {
                connection.rollback();
            }
            connection.close();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to close JDBC connection", ex);
        }
    }

    /**
     * 执行新增、修改、删除语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @param expectedCommandType 期望的 SQL 命令类型
     * @return 影响行数
     */
    private int executeUpdate(String statementId, Object parameter, SqlCommandType expectedCommandType) {
        MappedStatement mappedStatement = configuration.getMappedStatement(statementId);
        assertSqlCommandType(mappedStatement, expectedCommandType);
        return executor.update(connection, mappedStatement, parameter);
    }

    /**
     * 校验当前 API 调用和 Mapper XML 中的 SQL 类型是否匹配。
     *
     * @param mappedStatement SQL 映射
     * @param expectedCommandType 期望的 SQL 命令类型
     */
    private void assertSqlCommandType(MappedStatement mappedStatement, SqlCommandType expectedCommandType) {
        if (!expectedCommandType.equals(mappedStatement.getSqlCommandType())) {
            throw new IllegalArgumentException("Expected " + expectedCommandType
                    + " statement, but found " + mappedStatement.getSqlCommandType()
                    + ": " + mappedStatement.getStatementId());
        }
    }

    /**
     * 根据配置打开 JDBC 连接。
     *
     * @param configuration 全局配置
     * @return JDBC 连接
     */
    private Connection openConnection(Configuration configuration, boolean autoCommit) {
        try {
            // 按 MyBatis dataSource.driver 配置加载 JDBC 驱动类。
            Class.forName(configuration.getJdbcDriver());
            // 使用 DriverManager 创建 JDBC 连接。
            Connection newConnection = DriverManager.getConnection(configuration.getJdbcUrl(), configuration.getJdbcUsername(), configuration.getJdbcPassword());
            // MyBatis 的 openSession() 默认是手动提交；openSession(true) 才是自动提交。
            newConnection.setAutoCommit(autoCommit);
            return newConnection;
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("JDBC driver not found: " + configuration.getJdbcDriver(), ex);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to open JDBC connection", ex);
        }
    }
}
