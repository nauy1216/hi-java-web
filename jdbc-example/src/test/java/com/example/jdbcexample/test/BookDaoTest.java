package com.example.jdbcexample.test;

import com.example.jdbcexample.dao.BookDao;
import com.example.jdbcexample.model.Book;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BookDao 集成测试。
 */
class BookDaoTest {
    private final BookDao bookDao = new BookDao();
    private final String testIsbn = "978-7-JDBC-TEST";

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseSupport.assumeDatabaseReady();
        TestDatabaseSupport.deleteBookByIsbn(testIsbn);
    }

    @AfterEach
    void tearDown() throws SQLException {
        TestDatabaseSupport.deleteBookByIsbn(testIsbn);
    }

    @Test
    void shouldInsertFindUpdateAndDeleteBook() throws Exception {
        Book book = new Book();
        book.setIsbn(testIsbn);
        book.setTitle("JDBC 学习测试图书");
        book.setSubtitle("原生 JDBC CRUD");
        book.setCategoryId(7L);
        book.setPublisherId(1L);
        book.setPublishDate(LocalDate.of(2026, 7, 27));
        book.setLanguage("中文");
        book.setEdition("1版");
        book.setPrice(new BigDecimal("66.00"));
        book.setPages(256);
        book.setDescription("JUnit 中插入的测试图书");
        book.setCoverUrl(null);
        book.setStatus("published");

        long id = bookDao.insert(book);
        Optional<Book> foundById = bookDao.findById(id);
        assertTrue(foundById.isPresent());
        assertEquals(testIsbn, foundById.get().getIsbn());

        Optional<Book> foundByIsbn = bookDao.findByIsbn(testIsbn);
        assertTrue(foundByIsbn.isPresent());
        assertEquals("JDBC 学习测试图书", foundByIsbn.get().getTitle());

        int updatedRows = bookDao.updatePriceByIsbn(testIsbn, new BigDecimal("88.00"));
        assertEquals(1, updatedRows);
        assertEquals(new BigDecimal("88.00"), bookDao.findByIsbn(testIsbn).orElseThrow().getPrice());

        int statusRows = bookDao.updateStatusByIsbn(testIsbn, "offline");
        assertEquals(1, statusRows);
        assertEquals("offline", bookDao.findByIsbn(testIsbn).orElseThrow().getStatus());

        int deletedRows = bookDao.deleteByIsbn(testIsbn);
        assertEquals(1, deletedRows);
        assertFalse(bookDao.findByIsbn(testIsbn).isPresent());
    }

    @Test
    void shouldQueryBooksByKeywordAndCountByStatus() throws Exception {
        List<Book> javaBooks = bookDao.findByTitleKeyword("Java", 10, 0);
        long publishedCount = bookDao.countByStatus("published");

        assertFalse(javaBooks.isEmpty());
        assertTrue(publishedCount > 0);
    }
}
