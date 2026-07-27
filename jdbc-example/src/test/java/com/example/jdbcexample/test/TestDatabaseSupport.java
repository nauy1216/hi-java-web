package com.example.jdbcexample.test;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import org.junit.jupiter.api.Assumptions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据库测试辅助类。
 *
 * <p>这些测试是真实 JDBC 集成测试，需要本机已经启动 MySQL 并导入 library_system。
 * 如果数据库不可用，测试会跳过，而不是让整个项目构建失败。</p>
 */
final class TestDatabaseSupport {
    /**
     * 工具类不需要创建实例。
     */
    private TestDatabaseSupport() {
    }

    /**
     * 确认测试数据库可用。
     */
    static void assumeDatabaseReady() {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM book");
             ResultSet rs = statement.executeQuery()) {
            rs.next();
            Assumptions.assumeTrue(rs.getLong(1) > 0, "library_system.book has no data");
        } catch (SQLException ex) {
            Assumptions.abort("library_system database is not ready: " + ex.getMessage());
        }
    }

    /**
     * 删除测试图书，避免重复运行测试时 ISBN 冲突。
     *
     * @param isbn 测试 ISBN
     * @throws SQLException 数据库操作失败时抛出
     */
    static void deleteBookByIsbn(String isbn) throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM book WHERE isbn = ?")) {
            statement.setString(1, isbn);
            statement.executeUpdate();
        }
    }
}
