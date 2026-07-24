package com.example.tomcatexample.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC 数据库工具类。
 *
 * <p>这里保留最朴素的 JDBC 使用方式，让你能清楚看到原生 Servlet 项目里
 * “Servlet -> JDBC -> MySQL”的调用链路。</p>
 */
public final class Database {
    static {
        try {
            // MySQL Connector/J 5.x 在某些环境下不会自动注册驱动，显式加载最稳妥。
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * 工具类不需要实例化。
     */
    private Database() {
    }

    /**
     * 获取数据库连接。
     *
     * <p>学习项目先不使用连接池；真实生产项目一般会用 DataSource / 连接池管理连接。</p>
     *
     * @return JDBC 连接
     * @throws SQLException 获取连接失败时抛出
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.getUrl(), DatabaseConfig.getUser(), DatabaseConfig.getPassword());
    }
}
