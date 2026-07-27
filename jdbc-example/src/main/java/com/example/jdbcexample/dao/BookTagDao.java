package com.example.jdbcexample.dao;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import com.example.jdbcexample.jdbc.JdbcSqlLogger;
import com.example.jdbcexample.model.BookTag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

/**
 * 图书标签 DAO。
 *
 * <p>这个类主要演示 JDBC 批处理。批量插入时，不要每一条数据都单独执行一次 SQL，
 * 而是使用 addBatch 收集多组参数，再使用 executeBatch 一次提交给数据库。</p>
 */
public class BookTagDao {
    /**
     * 批量新增标签。
     *
     * @param tags 标签列表
     * @return 每条批处理语句影响的行数
     * @throws SQLException 数据库操作失败时抛出
     */
    public int[] batchInsert(List<BookTag> tags) throws SQLException {
        String sql = "INSERT INTO book_tag (tag_code, tag_name, status) VALUES (?, ?, ?)";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (BookTag tag : tags) {
                statement.setString(1, tag.getTagCode());
                statement.setString(2, tag.getTagName());
                statement.setString(3, tag.getStatus());
                statement.addBatch();
            }
            long startNanos = JdbcSqlLogger.before(sql, "batchSize=" + tags.size());
            int[] results = statement.executeBatch();
            JdbcSqlLogger.afterBatch(startNanos, results);
            return results;
        }
    }

    /**
     * 按标签编码前缀删除测试标签。
     *
     * @param tagCodePrefix 标签编码前缀
     * @return 影响行数
     * @throws SQLException 数据库操作失败时抛出
     */
    public int deleteByCodePrefix(String tagCodePrefix) throws SQLException {
        String sql = "DELETE FROM book_tag WHERE tag_code LIKE ?";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tagCodePrefix + "%");
            long startNanos = JdbcSqlLogger.before(sql, tagCodePrefix + "%");
            int rows = statement.executeUpdate();
            JdbcSqlLogger.afterUpdate(startNanos, rows);
            return rows;
        }
    }

    /**
     * 按标签编码前缀统计标签数量。
     *
     * @param tagCodePrefix 标签编码前缀
     * @return 标签数量
     * @throws SQLException 数据库操作失败时抛出
     */
    public long countByCodePrefix(String tagCodePrefix) throws SQLException {
        String sql = "SELECT COUNT(*) FROM book_tag WHERE tag_code LIKE ?";
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tagCodePrefix + "%");
            long startNanos = JdbcSqlLogger.before(sql, tagCodePrefix + "%");
            try (java.sql.ResultSet rs = statement.executeQuery()) {
                rs.next();
                JdbcSqlLogger.afterQuery(startNanos, 1);
                return rs.getLong(1);
            }
        }
    }
}
