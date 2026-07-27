package com.example.mybatisexample.test;

import com.example.mybatisexample.factory.MyBatisSqlSessionFactory;
import com.example.mybatisexample.mapper.BookTagMapper;
import com.example.mybatisexample.model.BookTag;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 批量操作 Mapper 集成测试。
 */
class BookTagMapperTest {
    /**
     * 测试标签前缀。
     */
    private final String testPrefix = "TAG_MYBATIS_BATCH_TEST_";

    /**
     * 每个测试执行前清理测试标签。
     */
    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
        deleteTestTags();
    }

    /**
     * 每个测试执行后清理测试标签。
     */
    @AfterEach
    void tearDown() {
        deleteTestTags();
    }

    /**
     * 测试 foreach 批量插入。
     */
    @Test
    void shouldInsertTagsByForeach() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession(false)) {
            BookTagMapper mapper = sqlSession.getMapper(BookTagMapper.class);
            int insertedRows = mapper.batchInsert(List.of(createTag("001"), createTag("002"), createTag("003")));
            sqlSession.commit();
            assertEquals(3, insertedRows);
        }
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            BookTagMapper mapper = sqlSession.getMapper(BookTagMapper.class);
            assertEquals(3, mapper.countByCodePrefix(testPrefix));
        }
    }

    /**
     * 创建测试标签。
     *
     * @param suffix 标签后缀
     * @return 测试标签
     */
    private BookTag createTag(String suffix) {
        BookTag tag = new BookTag();
        tag.setTagCode(testPrefix + suffix);
        tag.setTagName("MyBatis批量测试" + suffix);
        tag.setStatus("enabled");
        return tag;
    }

    /**
     * 删除测试标签。
     */
    private void deleteTestTags() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession(true)) {
            BookTagMapper mapper = sqlSession.getMapper(BookTagMapper.class);
            mapper.deleteByCodePrefix(testPrefix);
        }
    }
}
