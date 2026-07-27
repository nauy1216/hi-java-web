package com.example.jdbcexample.dao;

import com.example.jdbcexample.jdbc.JdbcConnectionFactory;
import com.example.jdbcexample.jdbc.JdbcSqlLogger;
import com.example.jdbcexample.model.Reader;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * 读者表 DAO。
 */
public class ReaderDao {
    /**
     * 查询一个正常状态的读者。
     *
     * @return 找到返回读者，找不到返回 Optional.empty()
     * @throws SQLException 数据库操作失败时抛出
     */
    public Optional<Reader> findFirstActiveReader() throws SQLException {
        String sql = """
                SELECT id, reader_no, name, phone, level_id, status
                FROM reader
                WHERE status = 'active'
                ORDER BY id ASC
                LIMIT 1
                """;
        try (Connection connection = JdbcConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            long startNanos = JdbcSqlLogger.before(sql);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    JdbcSqlLogger.afterQuery(startNanos, 1);
                    return Optional.of(mapReader(rs));
                }
                JdbcSqlLogger.afterQuery(startNanos, 0);
                return Optional.empty();
            }
        }
    }

    /**
     * 把 ResultSet 当前行映射成 Reader。
     *
     * @param rs 查询结果集
     * @return Reader 对象
     * @throws SQLException 读取字段失败时抛出
     */
    private Reader mapReader(ResultSet rs) throws SQLException {
        Reader reader = new Reader();
        reader.setId(rs.getLong("id"));
        reader.setReaderNo(rs.getString("reader_no"));
        reader.setName(rs.getString("name"));
        reader.setPhone(rs.getString("phone"));
        reader.setLevelId(rs.getLong("level_id"));
        reader.setStatus(rs.getString("status"));
        return reader;
    }
}
