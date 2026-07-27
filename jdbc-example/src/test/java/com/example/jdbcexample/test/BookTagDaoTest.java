package com.example.jdbcexample.test;

import com.example.jdbcexample.dao.BookTagDao;
import com.example.jdbcexample.model.BookTag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * JDBC 批处理集成测试。
 */
class BookTagDaoTest {
    private final BookTagDao bookTagDao = new BookTagDao();
    private final String testPrefix = "TAG_JDBC_BATCH_TEST_";

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseSupport.assumeDatabaseReady();
        bookTagDao.deleteByCodePrefix(testPrefix);
    }

    @AfterEach
    void tearDown() throws SQLException {
        bookTagDao.deleteByCodePrefix(testPrefix);
    }

    @Test
    void shouldInsertTagsByBatch() throws Exception {
        BookTag first = new BookTag();
        first.setTagCode(testPrefix + "001");
        first.setTagName("JDBC批处理测试001");
        first.setStatus("enabled");

        BookTag second = new BookTag();
        second.setTagCode(testPrefix + "002");
        second.setTagName("JDBC批处理测试002");
        second.setStatus("enabled");

        BookTag third = new BookTag();
        third.setTagCode(testPrefix + "003");
        third.setTagName("JDBC批处理测试003");
        third.setStatus("enabled");

        int[] results = bookTagDao.batchInsert(List.of(first, second, third));

        assertEquals(3, results.length);
        assertEquals(3, bookTagDao.countByCodePrefix(testPrefix));
    }
}
