package com.example.jdbcexample.test;

import com.example.jdbcexample.dao.BookCopyDao;
import com.example.jdbcexample.dao.ReaderDao;
import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import com.example.jdbcexample.model.BookCopy;
import com.example.jdbcexample.model.Reader;
import com.example.jdbcexample.service.BorrowService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 借阅事务集成测试。
 */
class BorrowServiceTest {
    private final ReaderDao readerDao = new ReaderDao();
    private final BookCopyDao bookCopyDao = new BookCopyDao();
    private final BorrowService borrowService = new BorrowService();
    private final String borrowNo = "BR_JDBC_TEST_001";
    private Long borrowedCopyId;

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseSupport.assumeDatabaseReady();
        deleteBorrowRecord();
    }

    @AfterEach
    void tearDown() throws SQLException {
        deleteBorrowRecord();
        if (borrowedCopyId != null) {
            resetCopyStatus(borrowedCopyId);
        }
    }

    @Test
    void shouldBorrowBookInTransaction() throws Exception {
        Optional<Reader> reader = readerDao.findFirstActiveReader();
        Optional<BookCopy> copy = bookCopyDao.findFirstAvailableCopy();

        assertTrue(reader.isPresent());
        assertTrue(copy.isPresent());

        borrowedCopyId = copy.get().getId();
        long borrowRecordId = borrowService.borrowBook(borrowNo, reader.get().getId(), borrowedCopyId, 1L);

        assertTrue(borrowRecordId > 0);
        assertEquals("borrowed", findCopyStatus(borrowedCopyId));
        assertEquals("borrowing", findBorrowStatus(borrowNo));
    }

    /**
     * 删除测试借阅记录。
     *
     * @throws SQLException 数据库操作失败时抛出
     */
    private void deleteBorrowRecord() throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM borrow_record WHERE borrow_no = ?")) {
            statement.setString(1, borrowNo);
            statement.executeUpdate();
        }
    }

    /**
     * 把测试馆藏副本恢复成 available。
     *
     * @param copyId 馆藏副本 ID
     * @throws SQLException 数据库操作失败时抛出
     */
    private void resetCopyStatus(long copyId) throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE book_copy SET status = 'available' WHERE id = ?")) {
            statement.setLong(1, copyId);
            statement.executeUpdate();
        }
    }

    /**
     * 查询馆藏副本状态。
     *
     * @param copyId 馆藏副本 ID
     * @return 状态
     * @throws SQLException 数据库操作失败时抛出
     */
    private String findCopyStatus(long copyId) throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT status FROM book_copy WHERE id = ?")) {
            statement.setLong(1, copyId);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }

    /**
     * 查询借阅记录状态。
     *
     * @param borrowNo 借阅单号
     * @return 状态
     * @throws SQLException 数据库操作失败时抛出
     */
    private String findBorrowStatus(String borrowNo) throws SQLException {
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT status FROM borrow_record WHERE borrow_no = ?")) {
            statement.setString(1, borrowNo);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }
}
