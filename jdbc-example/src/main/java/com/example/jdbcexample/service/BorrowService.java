package com.example.jdbcexample.service;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 借阅业务服务。
 *
 * <p>这个类用来演示原生 JDBC 事务。借书不是单条 SQL：
 * 需要新增 borrow_record，还要把 book_copy 状态改成 borrowed。
 * 两件事必须一起成功或一起失败。</p>
 */
public class BorrowService {
    /**
     * 借出一本馆藏副本。
     *
     * @param borrowNo 借阅单号
     * @param readerId 读者 ID
     * @param bookCopyId 馆藏副本 ID
     * @param adminUserId 操作管理员 ID
     * @return 借阅记录 ID
     * @throws SQLException 数据库操作失败时抛出
     */
    public long borrowBook(String borrowNo, long readerId, long bookCopyId, long adminUserId) throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                ensureCopyAvailable(connection, bookCopyId);
                long borrowRecordId = insertBorrowRecord(connection, borrowNo, readerId, bookCopyId, adminUserId);
                updateCopyStatus(connection, bookCopyId, "borrowed");
                connection.commit();
                return borrowRecordId;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
        }
    }

    /**
     * 清理测试借阅记录，并把馆藏副本恢复成 available。
     *
     * @param borrowNo 借阅单号
     * @param bookCopyId 馆藏副本 ID
     * @throws SQLException 数据库操作失败时抛出
     */
    public void cleanupBorrow(String borrowNo, long bookCopyId) throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM borrow_record WHERE borrow_no = ?")) {
                    statement.setString(1, borrowNo);
                    statement.executeUpdate();
                }
                updateCopyStatus(connection, bookCopyId, "available");
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
        }
    }

    /**
     * 确认馆藏副本处于可借状态。
     *
     * @param connection 当前事务连接
     * @param bookCopyId 馆藏副本 ID
     * @throws SQLException 数据库操作失败或副本不可借时抛出
     */
    private void ensureCopyAvailable(Connection connection, long bookCopyId) throws SQLException {
        String sql = "SELECT status FROM book_copy WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookCopyId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Book copy does not exist: " + bookCopyId);
                }
                String status = rs.getString("status");
                if (!"available".equals(status)) {
                    throw new SQLException("Book copy is not available: " + bookCopyId + ", status=" + status);
                }
            }
        }
    }

    /**
     * 新增借阅记录。
     *
     * @param connection 当前事务连接
     * @param borrowNo 借阅单号
     * @param readerId 读者 ID
     * @param bookCopyId 馆藏副本 ID
     * @param adminUserId 操作管理员 ID
     * @return 借阅记录 ID
     * @throws SQLException 数据库操作失败时抛出
     */
    private long insertBorrowRecord(Connection connection,
                                    String borrowNo,
                                    long readerId,
                                    long bookCopyId,
                                    long adminUserId) throws SQLException {
        String sql = """
                INSERT INTO borrow_record (
                  borrow_no, reader_id, book_copy_id, borrowed_at, due_at, status, created_by
                )
                VALUES (?, ?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 'borrowing', ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, borrowNo);
            statement.setLong(2, readerId);
            statement.setLong(3, bookCopyId);
            statement.setLong(4, adminUserId);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }
            }
            throw new SQLException("Insert borrow record succeeded but no generated key returned");
        }
    }

    /**
     * 更新馆藏副本状态。
     *
     * @param connection 当前事务连接
     * @param bookCopyId 馆藏副本 ID
     * @param status 新状态
     * @throws SQLException 数据库操作失败时抛出
     */
    private void updateCopyStatus(Connection connection, long bookCopyId, String status) throws SQLException {
        String sql = "UPDATE book_copy SET status = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setLong(2, bookCopyId);
            int updatedRows = statement.executeUpdate();
            if (updatedRows != 1) {
                throw new SQLException("Expected to update 1 book_copy row, actual=" + updatedRows);
            }
        }
    }
}
