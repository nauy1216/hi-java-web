package com.example.jdbcexample.test;

import com.example.jdbcexample.dao.LibraryQueryDao;
import com.example.jdbcexample.model.AdminPermissionView;
import com.example.jdbcexample.model.Book;
import com.example.jdbcexample.model.BookDetail;
import com.example.jdbcexample.model.BookSearchCondition;
import com.example.jdbcexample.model.BorrowRecordView;
import com.example.jdbcexample.model.CategoryBookCount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 复杂查询集成测试。
 */
class LibraryQueryDaoTest {
    private final LibraryQueryDao libraryQueryDao = new LibraryQueryDao();

    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
    }

    @Test
    void shouldSearchBooksWithDynamicConditions() throws Exception {
        BookSearchCondition condition = new BookSearchCondition();
        condition.setKeyword("Java");
        condition.setStatus("published");
        condition.setMinPrice(new BigDecimal("30.00"));
        condition.setMaxPrice(new BigDecimal("200.00"));
        condition.setLimit(5);
        condition.setOffset(0);

        List<Book> books = libraryQueryDao.searchBooks(condition);

        assertFalse(books.isEmpty());
        assertTrue(books.size() <= 5);
        assertTrue(books.stream().allMatch(book -> "published".equals(book.getStatus())));
    }

    @Test
    void shouldFindBookDetailsByJoinQuery() throws Exception {
        List<BookDetail> details = libraryQueryDao.findBookDetails("Java", 5);

        assertFalse(details.isEmpty());
        assertTrue(details.size() <= 5);
        assertTrue(details.stream().allMatch(detail -> detail.getCategoryName() != null));
        assertTrue(details.stream().allMatch(detail -> detail.getPublisherName() != null));
    }

    @Test
    void shouldCountBooksByCategory() throws Exception {
        List<CategoryBookCount> rows = libraryQueryDao.countBooksByCategory();

        assertFalse(rows.isEmpty());
        assertTrue(rows.stream().allMatch(row -> row.getBookCount() > 0));
    }

    @Test
    void shouldFindActiveBorrowRecords() throws Exception {
        List<BorrowRecordView> rows = libraryQueryDao.findActiveBorrowRecords(10);

        assertFalse(rows.isEmpty());
        assertTrue(rows.size() <= 10);
        assertTrue(rows.stream().allMatch(row -> row.getReaderName() != null));
        assertTrue(rows.stream().allMatch(row -> row.getBookTitle() != null));
    }

    @Test
    void shouldFindAdminPermissions() throws Exception {
        List<AdminPermissionView> rows = libraryQueryDao.findPermissionsByAdminUsername("admin");

        assertFalse(rows.isEmpty());
        assertTrue(rows.stream().anyMatch(row -> "book:view".equals(row.getPermissionCode())));
    }
}
