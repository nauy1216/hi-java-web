package com.example.mybatisexample.test;

import com.example.mybatisexample.factory.MyBatisSqlSessionFactory;
import com.example.mybatisexample.mapper.BookXmlMapper;
import com.example.mybatisexample.model.Book;
import com.example.mybatisexample.model.BookDetail;
import com.example.mybatisexample.model.BookSearchCondition;
import com.example.mybatisexample.model.CategoryBookCount;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * XML Mapper 集成测试。
 */
class BookXmlMapperTest {
    /**
     * 测试 ISBN。
     */
    private final String testIsbn = "978-7-MYBATIS-TEST";

    /**
     * 每个测试执行前准备数据库。
     */
    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
        TestDatabaseSupport.deleteBookByIsbn(testIsbn);
    }

    /**
     * 每个测试执行后清理数据库。
     */
    @AfterEach
    void tearDown() {
        TestDatabaseSupport.deleteBookByIsbn(testIsbn);
    }

    /**
     * 测试 XML Mapper 的增删改查。
     */
    @Test
    void shouldInsertSelectUpdateAndDeleteBookByXmlMapper() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession(false)) {
            BookXmlMapper mapper = sqlSession.getMapper(BookXmlMapper.class);
            Book book = createTestBook();
            int insertedRows = mapper.insert(book);
            assertEquals(1, insertedRows);
            assertNotNull(book.getId());
            Book foundById = mapper.selectById(book.getId());
            assertEquals(testIsbn, foundById.getIsbn());
            int updatedRows = mapper.updatePriceByIsbn(testIsbn, new BigDecimal("99.00"));
            assertEquals(1, updatedRows);
            Book foundByIsbn = mapper.selectByIsbn(testIsbn);
            assertEquals(new BigDecimal("99.00"), foundByIsbn.getPrice());
            int deletedRows = mapper.deleteByIsbn(testIsbn);
            assertEquals(1, deletedRows);
            sqlSession.commit();
        }
    }

    /**
     * 测试 XML Mapper 的动态 SQL。
     */
    @Test
    void shouldSearchBooksByDynamicSql() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            BookXmlMapper mapper = sqlSession.getMapper(BookXmlMapper.class);
            BookSearchCondition condition = new BookSearchCondition();
            condition.setKeyword("Java");
            condition.setStatus("published");
            condition.setMinPrice(new BigDecimal("30.00"));
            condition.setMaxPrice(new BigDecimal("200.00"));
            condition.setLimit(5);
            condition.setOffset(0);
            List<Book> books = mapper.search(condition);
            assertFalse(books.isEmpty());
            assertTrue(books.size() <= 5);
        }
    }

    /**
     * 测试 XML Mapper 的 JOIN、GROUP BY 和 selectMap。
     */
    @Test
    void shouldQueryJoinGroupByAndMapResult() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            BookXmlMapper mapper = sqlSession.getMapper(BookXmlMapper.class);
            List<BookDetail> details = mapper.selectBookDetails("Java", 5);
            List<CategoryBookCount> categoryCounts = mapper.countByCategory();
            Map<Long, Book> bookMap = mapper.selectPublishedBookMap();
            assertFalse(details.isEmpty());
            assertFalse(categoryCounts.isEmpty());
            assertFalse(bookMap.isEmpty());
        }
    }

    /**
     * 创建测试图书对象。
     *
     * @return 测试图书对象
     */
    private Book createTestBook() {
        Book book = new Book();
        book.setIsbn(testIsbn);
        book.setTitle("MyBatis 学习测试图书");
        book.setSubtitle("XML Mapper CRUD");
        book.setCategoryId(7L);
        book.setPublisherId(1L);
        book.setPublishDate(Date.valueOf("2026-07-27"));
        book.setLanguage("中文");
        book.setEdition("1版");
        book.setPrice(new BigDecimal("88.00"));
        book.setPages(300);
        book.setDescription("JUnit 中插入的 MyBatis 测试图书");
        book.setCoverUrl(null);
        book.setStatus("published");
        return book;
    }
}
