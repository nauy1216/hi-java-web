package com.example.minimybatis.session;

import com.example.minimybatis.binding.MapperProxy;
import com.example.minimybatis.executor.SimpleExecutor;
import com.example.minimybatis.mapping.Configuration;
import com.example.minimybatis.mapping.MappedStatement;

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
     * 创建默认 SqlSession。
     *
     * @param configuration 全局配置
     */
    public DefaultSqlSession(Configuration configuration) {
        this.configuration = configuration;
        this.connection = openConnection(configuration);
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
        return executor.query(connection, mappedStatement, parameter);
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
     * 关闭当前会话持有的 JDBC 连接。
     */
    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to close JDBC connection", ex);
        }
    }

    /**
     * 根据配置打开 JDBC 连接。
     *
     * @param configuration 全局配置
     * @return JDBC 连接
     */
    private Connection openConnection(Configuration configuration) {
        try {
            // 按 MyBatis dataSource.driver 配置加载 JDBC 驱动类。
            Class.forName(configuration.getJdbcDriver());
            // 使用 DriverManager 创建 JDBC 连接。
            return DriverManager.getConnection(configuration.getJdbcUrl(), configuration.getJdbcUsername(), configuration.getJdbcPassword());
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("JDBC driver not found: " + configuration.getJdbcDriver(), ex);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to open JDBC connection", ex);
        }
    }
}
