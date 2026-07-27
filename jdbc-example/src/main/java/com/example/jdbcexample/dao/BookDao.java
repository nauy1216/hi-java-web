package com.example.jdbcexample.dao;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import com.example.jdbcexample.jdbc.JdbcSqlLogger;
import com.example.jdbcexample.model.Book;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 图书表 DAO。
 *
 * <p>DAO 是 Data Access Object 的缩写，专门负责数据库访问。
 * 这个类不包含业务逻辑，只演示原生 JDBC 如何完成增删改查。</p>
 */
public class BookDao {
    /**
     * 新增图书。
     *
     * @param book 图书对象
     * @return 数据库生成的自增 ID
     * @throws SQLException 数据库操作失败时抛出
     */
    public long insert(Book book) throws SQLException {
        String sql = """
                INSERT INTO book (
                  isbn, title, subtitle, category_id, publisher_id, publish_date,
                  language, edition, price, pages, description, cover_url, status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindBookForInsert(statement, book);
            long startNanos = JdbcSqlLogger.before(sql, book.getIsbn(), book.getTitle(), book.getSubtitle(),
                    book.getCategoryId(), book.getPublisherId(), book.getPublishDate(), book.getLanguage(),
                    book.getEdition(), book.getPrice(), book.getPages(), book.getDescription(), book.getCoverUrl(),
                    book.getStatus());
            int rows = statement.executeUpdate();
            JdbcSqlLogger.afterUpdate(startNanos, rows);
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                }
            }
            throw new SQLException("Insert book succeeded but no generated key returned");
        }
    }

    /**
     * 按 ID 查询图书。
     *
     * @param id 图书 ID
     * @return 找到返回 Optional<Book>，找不到返回 Optional.empty()
     * @throws SQLException 数据库操作失败时抛出
     */
    public Optional<Book> findById(long id) throws SQLException {
        String sql = """
                SELECT id, isbn, title, subtitle, category_id, publisher_id, publish_date,
                       language, edition, price, pages, description, cover_url, status
                FROM book
                WHERE id = ?
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            long startNanos = JdbcSqlLogger.before(sql, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    JdbcSqlLogger.afterQuery(startNanos, 1);
                    return Optional.of(mapBook(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, 0);
                return Optional.empty();
            }
        }
    }

    /**
     * 按 ISBN 查询图书。
     *
     * @param isbn ISBN
     * @return 找到返回 Optional<Book>，找不到返回 Optional.empty()
     * @throws SQLException 数据库操作失败时抛出
     */
    public Optional<Book> findByIsbn(String isbn) throws SQLException {
        String sql = """
                SELECT id, isbn, title, subtitle, category_id, publisher_id, publish_date,
                       language, edition, price, pages, description, cover_url, status
                FROM book
                WHERE isbn = ?
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            long startNanos = JdbcSqlLogger.before(sql, isbn);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    JdbcSqlLogger.afterQuery(startNanos, 1);
                    return Optional.of(mapBook(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, 0);
                return Optional.empty();
            }
        }
    }

    /**
     * 按书名关键字分页查询。
     *
     * @param keyword 书名关键字
     * @param limit 返回条数
     * @param offset 跳过条数
     * @return 图书列表
     * @throws SQLException 数据库操作失败时抛出
     */
    public List<Book> findByTitleKeyword(String keyword, int limit, int offset) throws SQLException {
        String sql = """
                SELECT id, isbn, title, subtitle, category_id, publisher_id, publish_date,
                       language, edition, price, pages, description, cover_url, status
                FROM book
                WHERE title LIKE ?
                ORDER BY id ASC
                LIMIT ? OFFSET ?
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword + "%");
            statement.setInt(2, limit);
            statement.setInt(3, offset);
            long startNanos = JdbcSqlLogger.before(sql, "%" + keyword + "%", limit, offset);
            try (ResultSet rs = statement.executeQuery()) {
                List<Book> books = new ArrayList<>();
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, books.size());
                return books;
            }
        }
    }

    /**
     * 修改图书价格。
     *
     * @param isbn ISBN
     * @param price 新价格
     * @return 影响行数
     * @throws SQLException 数据库操作失败时抛出
     */
    public int updatePriceByIsbn(String isbn, BigDecimal price) throws SQLException {
        String sql = "UPDATE book SET price = ? WHERE isbn = ?";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, price);
            statement.setString(2, isbn);
            long startNanos = JdbcSqlLogger.before(sql, price, isbn);
            int rows = statement.executeUpdate();
            JdbcSqlLogger.afterUpdate(startNanos, rows);
            return rows;
        }
    }

    /**
     * 修改图书状态。
     *
     * @param isbn ISBN
     * @param status 新状态
     * @return 影响行数
     * @throws SQLException 数据库操作失败时抛出
     */
    public int updateStatusByIsbn(String isbn, String status) throws SQLException {
        String sql = "UPDATE book SET status = ? WHERE isbn = ?";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, isbn);
            long startNanos = JdbcSqlLogger.before(sql, status, isbn);
            int rows = statement.executeUpdate();
            JdbcSqlLogger.afterUpdate(startNanos, rows);
            return rows;
        }
    }

    /**
     * 按 ISBN 删除图书。
     *
     * @param isbn ISBN
     * @return 影响行数
     * @throws SQLException 数据库操作失败时抛出
     */
    public int deleteByIsbn(String isbn) throws SQLException {
        String sql = "DELETE FROM book WHERE isbn = ?";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            long startNanos = JdbcSqlLogger.before(sql, isbn);
            int rows = statement.executeUpdate();
            JdbcSqlLogger.afterUpdate(startNanos, rows);
            return rows;
        }
    }

    /**
     * 按状态统计图书数量。
     *
     * @param status 图书状态
     * @return 图书数量
     * @throws SQLException 数据库操作失败时抛出
     */
    public long countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM book WHERE status = ?";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            long startNanos = JdbcSqlLogger.before(sql, status);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                JdbcSqlLogger.afterQuery(startNanos, 1);
                return rs.getLong(1);
            }
        }
    }

    /**
     * 绑定 INSERT 参数。
     *
     * @param statement PreparedStatement
     * @param book 图书对象
     * @throws SQLException 参数绑定失败时抛出
     */
    private void bindBookForInsert(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getIsbn());
        statement.setString(2, book.getTitle());
        statement.setString(3, book.getSubtitle());
        statement.setLong(4, book.getCategoryId());
        statement.setLong(5, book.getPublisherId());
        if (book.getPublishDate() == null) {
            statement.setNull(6, Types.DATE);
        } else {
            statement.setDate(6, Date.valueOf(book.getPublishDate()));
        }
        statement.setString(7, book.getLanguage());
        statement.setString(8, book.getEdition());
        statement.setBigDecimal(9, book.getPrice());
        if (book.getPages() == null) {
            statement.setNull(10, Types.INTEGER);
        } else {
            statement.setInt(10, book.getPages());
        }
        statement.setString(11, book.getDescription());
        statement.setString(12, book.getCoverUrl());
        statement.setString(13, book.getStatus());
    }

    /**
     * 把 ResultSet 当前行映射成 Book 对象。
     *
     * @param rs 查询结果集
     * @return Book 对象
     * @throws SQLException 读取字段失败时抛出
     */
    private Book mapBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getLong("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setSubtitle(rs.getString("subtitle"));
        book.setCategoryId(rs.getLong("category_id"));
        book.setPublisherId(rs.getLong("publisher_id"));
        Date publishDate = rs.getDate("publish_date");
        book.setPublishDate(publishDate == null ? null : publishDate.toLocalDate());
        book.setLanguage(rs.getString("language"));
        book.setEdition(rs.getString("edition"));
        book.setPrice(rs.getBigDecimal("price"));
        int pages = rs.getInt("pages");
        book.setPages(rs.wasNull() ? null : pages);
        book.setDescription(rs.getString("description"));
        book.setCoverUrl(rs.getString("cover_url"));
        book.setStatus(rs.getString("status"));
        return book;
    }
}
