package com.example.mybatisplusexample.test;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatisplusexample.factory.MybatisPlusFactory;
import com.example.mybatisplusexample.mapper.BookMapper;
import com.example.mybatisplusexample.model.Book;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BaseMapper、条件构造器和分页 API。
 */
class BookMapperApiTest {
    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
    }

    @Test
    void shouldUseBaseMapperQueryMethods() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            Book first = mapper.selectOne(Wrappers.<Book>lambdaQuery()
                    .eq(Book::getStatus, "published")
                    .orderByAsc(Book::getId)
                    .last("LIMIT 1"));

            assertNotNull(first);
            assertNotNull(mapper.selectById(first.getId()));
            assertFalse(mapper.selectByIds(List.of(first.getId())).isEmpty());
            assertFalse(mapper.selectByMap(Map.of("status", "published")).isEmpty());
            assertTrue(mapper.selectCount(Wrappers.<Book>lambdaQuery()
                    .eq(Book::getStatus, "published")) > 0);
        }
    }

    @Test
    void shouldBuildConditionsWithQueryWrapper() {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.select("id", "isbn", "title", "price", "status")
                .eq("status", "published")
                .like("title", "Java")
                .ge("price", new BigDecimal("30.00"))
                .le("price", new BigDecimal("200.00"))
                .orderByDesc("price");

        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            List<Book> books = sqlSession.getMapper(BookMapper.class).selectList(wrapper);
            assertFalse(books.isEmpty());
            assertTrue(books.stream().allMatch(book -> book.getTitle().contains("Java")));
        }
    }

    @Test
    void shouldBuildTypeSafeConditionsWithLambdaWrapper() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            List<Book> books = mapper.selectList(Wrappers.<Book>lambdaQuery()
                    .eq(Book::getStatus, "published")
                    .in(Book::getCategoryId, List.of(6L, 7L, 8L))
                    .isNotNull(Book::getPrice)
                    .orderByAsc(Book::getId));
            assertFalse(books.isEmpty());
        }
    }

    @Test
    void shouldReturnMapAndSingleColumnResults() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            List<Map<String, Object>> rows = mapper.selectMaps(new QueryWrapper<Book>()
                    .select("status", "COUNT(*) AS book_count")
                    .groupBy("status")
                    .orderByAsc("status"));
            List<Object> titles = mapper.selectObjs(Wrappers.<Book>query()
                    .select("title")
                    .eq("status", "published")
                    .last("LIMIT 5"));

            assertFalse(rows.isEmpty());
            assertFalse(titles.isEmpty());
        }
    }

    @Test
    void shouldUsePaginationInterceptor() {
        Page<Book> request = Page.of(1, 5);
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            IPage<Book> result = sqlSession.getMapper(BookMapper.class).selectPage(
                    request,
                    Wrappers.<Book>lambdaQuery()
                            .eq(Book::getStatus, "published")
                            .orderByAsc(Book::getId)
            );

            assertTrue(result.getTotal() > 0);
            assertTrue(result.getRecords().size() <= 5);
            assertTrue(result.getPages() >= 1);
        }
    }
}
