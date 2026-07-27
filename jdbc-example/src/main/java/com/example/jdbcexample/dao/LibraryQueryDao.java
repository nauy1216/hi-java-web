package com.example.jdbcexample.dao;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import com.example.jdbcexample.jdbc.JdbcSqlLogger;
import com.example.jdbcexample.model.AdminPermissionView;
import com.example.jdbcexample.model.Book;
import com.example.jdbcexample.model.BookDetail;
import com.example.jdbcexample.model.BookSearchCondition;
import com.example.jdbcexample.model.BorrowRecordView;
import com.example.jdbcexample.model.CategoryBookCount;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书管理系统复杂查询 DAO。
 *
 * <p>这里集中演示日常 JDBC 最常见的查询写法：
 * 动态 SQL、分页、JOIN、多对多查询、GROUP BY 聚合。</p>
 */
public class LibraryQueryDao {
    /**
     * 根据不固定条件查询图书。
     *
     * @param condition 查询条件
     * @return 图书列表
     * @throws SQLException 数据库操作失败时抛出
     */
    public List<Book> searchBooks(BookSearchCondition condition) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT id, isbn, title, subtitle, category_id, publisher_id, publish_date,
                       language, edition, price, pages, description, cover_url, status
                FROM book
                WHERE 1 = 1
                """);
        List<Object> params = new ArrayList<>();

        if (hasText(condition.getKeyword())) {
            sql.append(" AND (title LIKE ? OR isbn LIKE ?)");
            String keyword = "%" + condition.getKeyword() + "%";
            params.add(keyword);
            params.add(keyword);
        }
        if (condition.getCategoryId() != null) {
            sql.append(" AND category_id = ?");
            params.add(condition.getCategoryId());
        }
        if (hasText(condition.getStatus())) {
            sql.append(" AND status = ?");
            params.add(condition.getStatus());
        }
        if (condition.getMinPrice() != null) {
            sql.append(" AND price >= ?");
            params.add(condition.getMinPrice());
        }
        if (condition.getMaxPrice() != null) {
            sql.append(" AND price <= ?");
            params.add(condition.getMaxPrice());
        }

        sql.append(" ORDER BY id ASC LIMIT ? OFFSET ?");
        params.add(condition.getLimit());
        params.add(condition.getOffset());

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindParams(statement, params);
            long startNanos = JdbcSqlLogger.before(sql.toString(), params.toArray());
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
     * 查询图书详情列表。
     *
     * @param keyword 书名关键字
     * @param limit 返回条数
     * @return 图书详情列表
     * @throws SQLException 数据库操作失败时抛出
     */
    public List<BookDetail> findBookDetails(String keyword, int limit) throws SQLException {
        String sql = """
                SELECT b.id AS book_id,
                       b.isbn,
                       b.title,
                       c.category_name,
                       p.publisher_name,
                       GROUP_CONCAT(DISTINCT a.author_name ORDER BY ba.author_order SEPARATOR ', ') AS authors,
                       b.price,
                       COUNT(CASE WHEN bc.status = 'available' THEN 1 END) AS available_copy_count
                FROM book b
                JOIN book_category c ON c.id = b.category_id
                JOIN publisher p ON p.id = b.publisher_id
                LEFT JOIN book_author ba ON ba.book_id = b.id
                LEFT JOIN author a ON a.id = ba.author_id
                LEFT JOIN book_copy bc ON bc.book_id = b.id
                WHERE b.title LIKE ?
                GROUP BY b.id, b.isbn, b.title, c.category_name, p.publisher_name, b.price
                ORDER BY b.id ASC
                LIMIT ?
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword + "%");
            statement.setInt(2, limit);
            long startNanos = JdbcSqlLogger.before(sql, "%" + keyword + "%", limit);
            try (ResultSet rs = statement.executeQuery()) {
                List<BookDetail> details = new ArrayList<>();
                while (rs.next()) {
                    details.add(mapBookDetail(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, details.size());
                return details;
            }
        }
    }

    /**
     * 按分类统计图书数量。
     *
     * @return 分类统计列表
     * @throws SQLException 数据库操作失败时抛出
     */
    public List<CategoryBookCount> countBooksByCategory() throws SQLException {
        String sql = """
                SELECT c.id AS category_id,
                       c.category_name,
                       COUNT(b.id) AS book_count
                FROM book_category c
                LEFT JOIN book b ON b.category_id = c.id
                GROUP BY c.id, c.category_name
                HAVING COUNT(b.id) > 0
                ORDER BY book_count DESC, c.id ASC
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            long startNanos = JdbcSqlLogger.before(sql);
            try (ResultSet rs = statement.executeQuery()) {
                List<CategoryBookCount> rows = new ArrayList<>();
                while (rs.next()) {
                    CategoryBookCount row = new CategoryBookCount();
                    row.setCategoryId(rs.getLong("category_id"));
                    row.setCategoryName(rs.getString("category_name"));
                    row.setBookCount(rs.getLong("book_count"));
                    rows.add(row);
                }
                JdbcSqlLogger.afterQuery(startNanos, rows.size());
                return rows;
            }
        }
    }

    /**
     * 查询当前未归还的借阅记录。
     *
     * @param limit 返回条数
     * @return 借阅记录展示列表
     * @throws SQLException 数据库操作失败时抛出
     */
    public List<BorrowRecordView> findActiveBorrowRecords(int limit) throws SQLException {
        String sql = """
                SELECT br.borrow_no,
                       r.name AS reader_name,
                       b.title AS book_title,
                       bc.copy_code,
                       br.borrowed_at,
                       br.due_at,
                       br.status
                FROM borrow_record br
                JOIN reader r ON r.id = br.reader_id
                JOIN book_copy bc ON bc.id = br.book_copy_id
                JOIN book b ON b.id = bc.book_id
                WHERE br.status IN ('borrowing', 'overdue')
                ORDER BY br.due_at ASC
                LIMIT ?
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            long startNanos = JdbcSqlLogger.before(sql, limit);
            try (ResultSet rs = statement.executeQuery()) {
                List<BorrowRecordView> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapBorrowRecordView(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, rows.size());
                return rows;
            }
        }
    }

    /**
     * 查询管理员拥有的权限。
     *
     * @param username 管理员用户名
     * @return 权限列表
     * @throws SQLException 数据库操作失败时抛出
     */
    public List<AdminPermissionView> findPermissionsByAdminUsername(String username) throws SQLException {
        String sql = """
                SELECT au.username,
                       r.role_name,
                       p.permission_code,
                       p.permission_name,
                       p.permission_type,
                       p.path,
                       p.method
                FROM admin_user au
                JOIN admin_user_role aur ON aur.admin_user_id = au.id
                JOIN role r ON r.id = aur.role_id
                JOIN role_permission rp ON rp.role_id = r.id
                JOIN permission p ON p.id = rp.permission_id
                WHERE au.username = ?
                  AND au.status = 'enabled'
                  AND r.status = 'enabled'
                  AND p.status = 'enabled'
                ORDER BY r.id ASC, p.sort_order ASC, p.id ASC
                """;

        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            long startNanos = JdbcSqlLogger.before(sql, username);
            try (ResultSet rs = statement.executeQuery()) {
                List<AdminPermissionView> rows = new ArrayList<>();
                while (rs.next()) {
                    AdminPermissionView row = new AdminPermissionView();
                    row.setUsername(rs.getString("username"));
                    row.setRoleName(rs.getString("role_name"));
                    row.setPermissionCode(rs.getString("permission_code"));
                    row.setPermissionName(rs.getString("permission_name"));
                    row.setPermissionType(rs.getString("permission_type"));
                    row.setPath(rs.getString("path"));
                    row.setMethod(rs.getString("method"));
                    rows.add(row);
                }
                JdbcSqlLogger.afterQuery(startNanos, rows.size());
                return rows;
            }
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private void bindParams(PreparedStatement statement, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            statement.setObject(i + 1, params.get(i));
        }
    }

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

    private BookDetail mapBookDetail(ResultSet rs) throws SQLException {
        BookDetail detail = new BookDetail();
        detail.setBookId(rs.getLong("book_id"));
        detail.setIsbn(rs.getString("isbn"));
        detail.setTitle(rs.getString("title"));
        detail.setCategoryName(rs.getString("category_name"));
        detail.setPublisherName(rs.getString("publisher_name"));
        detail.setAuthors(rs.getString("authors"));
        detail.setPrice(rs.getBigDecimal("price"));
        detail.setAvailableCopyCount(rs.getLong("available_copy_count"));
        return detail;
    }

    private BorrowRecordView mapBorrowRecordView(ResultSet rs) throws SQLException {
        BorrowRecordView row = new BorrowRecordView();
        row.setBorrowNo(rs.getString("borrow_no"));
        row.setReaderName(rs.getString("reader_name"));
        row.setBookTitle(rs.getString("book_title"));
        row.setCopyCode(rs.getString("copy_code"));
        row.setBorrowedAt(toLocalDateTime(rs.getTimestamp("borrowed_at")));
        row.setDueAt(toLocalDateTime(rs.getTimestamp("due_at")));
        row.setStatus(rs.getString("status"));
        return row;
    }

    private java.time.LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
