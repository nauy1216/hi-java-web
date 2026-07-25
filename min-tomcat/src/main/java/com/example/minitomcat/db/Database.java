package com.example.minitomcat.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 数据库连接工具类。
 *
 * <p>这里故意不引入连接池，让学习者能直接看到原生 JDBC 的入口：
 * {@link DriverManager#getConnection(String, String, String)}。</p>
 */
public final class Database {
    /**
     * 工具类不需要创建实例。
     */
    private Database() {
        // 私有构造器防止外部创建工具类实例。
    }

    /**
     * 创建一个新的数据库连接。
     *
     * <p>每次请求创建连接、查询完成后关闭连接。这不是生产级最佳实践，
     * 但对于学习 JDBC 生命周期最直观。</p>
     *
     * @return JDBC 连接
     * @throws SQLException 数据库连接失败时抛出
     */
    public static Connection getConnection() throws SQLException {
        // 使用 DriverManager 创建原生 JDBC 连接。
        return DriverManager.getConnection(
                // JDBC URL 来自配置类，可被环境变量覆盖。
                DatabaseConfig.getUrl(),
                // 数据库用户名来自配置类。
                DatabaseConfig.getUser(),
                // 数据库密码来自配置类。
                DatabaseConfig.getPassword()
        );
    }
}
