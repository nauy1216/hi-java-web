package com.example.jdbcexample.dao;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import com.example.jdbcexample.jdbc.JdbcSqlLogger;
import com.example.jdbcexample.model.BookCopy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * 图书副本 DAO。
 */
public class BookCopyDao {
    /**
     * 查询一个可借的馆藏副本。
     *
     * @return 找到返回副本，找不到返回 Optional.empty()
     * @throws SQLException 数据库操作失败时抛出
     */
    public Optional<BookCopy> findFirstAvailableCopy() throws SQLException {
        String sql = """
                SELECT id, book_id, copy_code, bookshelf_id, status
                FROM book_copy
                WHERE status = 'available'
                ORDER BY id ASC
                LIMIT 1
                """;
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            long startNanos = JdbcSqlLogger.before(sql);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    JdbcSqlLogger.afterQuery(startNanos, 1);
                    return Optional.of(mapBookCopy(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, 0);
                return Optional.empty();
            }
        }
    }

    /**
     * 把 ResultSet 当前行映射成 BookCopy。
     *
     * @param rs 查询结果集
     * @return BookCopy 对象
     * @throws SQLException 读取字段失败时抛出
     */
    private BookCopy mapBookCopy(ResultSet rs) throws SQLException {
        BookCopy copy = new BookCopy();
        copy.setId(rs.getLong("id"));
        copy.setBookId(rs.getLong("book_id"));
        copy.setCopyCode(rs.getString("copy_code"));
        copy.setBookshelfId(rs.getLong("bookshelf_id"));
        copy.setStatus(rs.getString("status"));
        return copy;
    }
}
