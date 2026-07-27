package com.example.jdbcexample.jdbc;

import com.example.jdbcexample.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC 连接工厂。
 *
 * <p>这里故意不使用连接池，让你能直接看到 JDBC 最原始的入口：
 * {@link DriverManager#getConnection(String, String, String)}。</p>
 */
public final class JdbcConnectionFactory {
    /**
     * 工具类不需要创建实例。
     */
    private JdbcConnectionFactory() {
    }

    /**
     * 创建一个新的数据库连接。
     *
     * <p>调用方使用完成后必须关闭连接，推荐使用 try-with-resources。</p>
     *
     * @return JDBC 连接
     * @throws SQLException 连接失败时抛出
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword()
        );
    }
}
