package com.example.jdbcexample.test;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JDBC 连接工厂集成测试。
 */
class JdbcConnectionFactoryTest {
    private final String testPrefix = "TAG_FACTORY_TEST_";

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseSupport.assumeDatabaseReady();
        deleteTestTags();
    }

    @AfterEach
    void tearDown() throws SQLException {
        deleteTestTags();
    }

    @Test
    void shouldCheckDatabaseConnection() {
        assertTrue(JdbcConnectionFactory.canConnect());
        assertTrue(JdbcConnectionFactory.describeConnection().contains("library_system"));
    }

    @Test
    void shouldCreateManualCommitConnection() throws Exception {
        try (Connection connection = JdbcConnectionFactory.getManualCommitConnection()) {
            assertFalse(connection.getAutoCommit());
        }
    }

    @Test
    void shouldExecuteReadOnlyCallback() throws Exception {
        Long bookCount = JdbcConnectionFactory.executeReadOnly(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM book");
                 ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        });

        assertTrue(bookCount > 0);
    }

    @Test
    void shouldCommitTransactionCallback() throws Exception {
        Integer insertedRows = JdbcConnectionFactory.executeInTransaction(connection -> {
            String sql = "INSERT INTO book_tag (tag_code, tag_name, status) VALUES (?, ?, 'enabled')";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, testPrefix + "COMMIT");
                statement.setString(2, "连接工厂事务提交测试");
                return statement.executeUpdate();
            }
        });

        assertEquals(1, insertedRows);
        assertEquals(1, countTestTags());
    }

    @Test
    void shouldRollbackTransactionCallbackWhenSqlExceptionOccurs() throws Exception {
        assertThrows(SQLException.class, () -> JdbcConnectionFactory.executeInTransaction(connection -> {
            String sql = "INSERT INTO book_tag (tag_code, tag_name, status) VALUES (?, ?, 'enabled')";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, testPrefix + "ROLLBACK");
                statement.setString(2, "连接工厂事务回滚测试");
                statement.executeUpdate();
            }
            throw new SQLException("模拟业务失败，应该触发 rollback");
        }));

        assertEquals(0, countTestTags());
    }

    @Test
    void shouldExecuteNormalConnectionCallback() throws Exception {
        String databaseName = JdbcConnectionFactory.executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("SELECT DATABASE()");
                 ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        });

        assertEquals("library_system", databaseName);
    }

    private void deleteTestTags() throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM book_tag WHERE tag_code LIKE ?")) {
            statement.setString(1, testPrefix + "%");
            statement.executeUpdate();
        }
    }

    private long countTestTags() throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM book_tag WHERE tag_code LIKE ?")) {
            statement.setString(1, testPrefix + "%");
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
