package com.example.mybatisexample.test;

import com.example.mybatisexample.factory.MyBatisSqlSessionFactory;
import com.example.mybatisexample.mapper.BookXmlMapper;
import com.example.mybatisexample.model.Book;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SqlSession 官方核心 API 用法测试。
 */
class SqlSessionApiTest {
    /**
     * 测试 ISBN。
     */
    private final String testIsbn = "978-7-MYBATIS-API";

    /**
     * 每个测试执行前准备数据库。
     */
    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
        TestDatabaseSupport.deleteBookByIsbn(testIsbn);
    }

    /**
     * 测试 SqlSessionFactory 的创建和 openSession。
     */
    @Test
    void shouldOpenSessionFromFactory() {
        SqlSessionFactory sqlSessionFactory = MyBatisSqlSessionFactory.getSqlSessionFactory();
        assertNotNull(sqlSessionFactory);
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            assertNotNull(sqlSession.getConnection());
        }
    }

    /**
     * 测试 selectOne API。
     */
    @Test
    void shouldUseSelectOne() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Long count = sqlSession.selectOne("com.example.mybatisexample.mapper.BookXmlMapper.countBookRowsForTest");
            assertTrue(count > 0);
        }
    }

    /**
     * 测试 selectList API。
     */
    @Test
    void shouldUseSelectList() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", "Java");
            params.put("limit", 10);
            params.put("offset", 0);
            List<Book> books = sqlSession.selectList(
                    "com.example.mybatisexample.mapper.BookXmlMapper.selectByTitleKeyword",
                    params
            );
            assertFalse(books.isEmpty());
        }
    }

    /**
     * 测试 selectList 加 RowBounds API。
     */
    @Test
    void shouldUseRowBounds() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Map<String, Object> params = new HashMap<>();
            params.put("keyword", "Java");
            params.put("limit", 20);
            params.put("offset", 0);
            List<Book> books = sqlSession.selectList(
                    "com.example.mybatisexample.mapper.BookXmlMapper.selectByTitleKeyword",
                    params,
                    new RowBounds(0, 3)
            );
            assertTrue(books.size() <= 3);
        }
    }

    /**
     * 测试 selectMap API。
     */
    @Test
    void shouldUseSelectMap() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Map<Long, Book> bookMap = sqlSession.selectMap(
                    "com.example.mybatisexample.mapper.BookXmlMapper.selectPublishedBookMap",
                    "id"
            );
            assertFalse(bookMap.isEmpty());
        }
    }

    /**
     * 测试 selectCursor API。
     */
    @Test
    void shouldUseSelectCursor() throws Exception {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession();
             Cursor<Book> cursor = sqlSession.selectCursor("com.example.mybatisexample.mapper.BookXmlMapper.selectPublishedBookMap")) {
            int count = 0;
            for (Book ignored : cursor) {
                count++;
                if (count >= 3) {
                    break;
                }
            }
            assertEquals(3, count);
        }
    }

    /**
     * 测试 insert、update、delete 和 commit API。
     */
    @Test
    void shouldUseInsertUpdateDeleteAndCommit() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession(false)) {
            Book book = createTestBook();
            int insertedRows = sqlSession.insert("com.example.mybatisexample.mapper.BookXmlMapper.insert", book);
            int updatedRows = sqlSession.update(
                    "com.example.mybatisexample.mapper.BookXmlMapper.updatePriceByIsbn",
                    Map.of("isbn", testIsbn, "price", new BigDecimal("77.00"))
            );
            sqlSession.commit();
            assertEquals(1, insertedRows);
            assertEquals(1, updatedRows);
        }
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Book book = sqlSession.selectOne("com.example.mybatisexample.mapper.BookXmlMapper.selectByIsbn", testIsbn);
            assertEquals(new BigDecimal("77.00"), book.getPrice());
            int deletedRows = sqlSession.delete("com.example.mybatisexample.mapper.BookXmlMapper.deleteByIsbn", testIsbn);
            sqlSession.commit();
            assertEquals(1, deletedRows);
        }
    }

    /**
     * 测试 rollback API。
     */
    @Test
    void shouldUseRollback() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession(false)) {
            Book book = createTestBook();
            sqlSession.insert("com.example.mybatisexample.mapper.BookXmlMapper.insert", book);
            sqlSession.rollback();
        }
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Book book = sqlSession.selectOne("com.example.mybatisexample.mapper.BookXmlMapper.selectByIsbn", testIsbn);
            assertNull(book);
        }
    }

    /**
     * 测试 clearCache 和 getMapper API。
     */
    @Test
    void shouldUseClearCacheAndGetMapper() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            BookXmlMapper mapper = sqlSession.getMapper(BookXmlMapper.class);
            List<Book> firstQuery = mapper.selectByTitleKeyword("Java", 5, 0);
            sqlSession.clearCache();
            List<Book> secondQuery = mapper.selectByTitleKeyword("Java", 5, 0);
            assertEquals(firstQuery.size(), secondQuery.size());
        }
    }

    /**
     * 测试事务模板提交。
     */
    @Test
    void shouldUseTransactionTemplateCommit() {
        Integer insertedRows = MyBatisSqlSessionFactory.executeInTransaction(sqlSession -> {
            Book book = createTestBook();
            return sqlSession.insert("com.example.mybatisexample.mapper.BookXmlMapper.insert", book);
        });
        assertEquals(1, insertedRows);
        TestDatabaseSupport.deleteBookByIsbn(testIsbn);
    }

    /**
     * 测试事务模板回滚。
     */
    @Test
    void shouldUseTransactionTemplateRollback() {
        assertThrows(RuntimeException.class, () -> MyBatisSqlSessionFactory.executeInTransaction(sqlSession -> {
            Book book = createTestBook();
            sqlSession.insert("com.example.mybatisexample.mapper.BookXmlMapper.insert", book);
            throw new RuntimeException("模拟业务失败，应该触发 rollback");
        }));
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            Book book = sqlSession.selectOne("com.example.mybatisexample.mapper.BookXmlMapper.selectByIsbn", testIsbn);
            assertNull(book);
        }
    }

    /**
     * 测试 Java 代码配置方式能创建 SqlSessionFactory。
     */
    @Test
    void shouldBuildSqlSessionFactoryByJavaConfig() {
        SqlSessionFactory sqlSessionFactory = MyBatisSqlSessionFactory.buildFromJavaConfig();
        assertNotNull(sqlSessionFactory);
    }

    /**
     * 创建测试图书对象。
     *
     * @return 测试图书对象
     */
    private Book createTestBook() {
        Book book = new Book();
        book.setIsbn(testIsbn);
        book.setTitle("MyBatis API 学习测试图书");
        book.setSubtitle("SqlSession API");
        book.setCategoryId(7L);
        book.setPublisherId(1L);
        book.setPublishDate(Date.valueOf("2026-07-27"));
        book.setLanguage("中文");
        book.setEdition("1版");
        book.setPrice(new BigDecimal("66.00"));
        book.setPages(280);
        book.setDescription("用于学习 SqlSession API 的测试图书");
        book.setCoverUrl(null);
        book.setStatus("published");
        return book;
    }
}
