package com.example.minimybatis.test;

import com.example.minimybatis.builder.SqlSessionFactoryBuilder;
import com.example.minimybatis.io.Resources;
import com.example.minimybatis.session.SqlSession;
import com.example.minimybatis.session.SqlSessionFactory;
import com.example.minimybatis.test.fixture.Book;
import com.example.minimybatis.test.fixture.BookCondition;
import com.example.minimybatis.test.fixture.BookMapper;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 阶段 1：最小闭环集成测试。
 */
class MiniMyBatisStageOneTest {
    /**
     * 测试配置文件路径。
     */
    private static final String CONFIG_RESOURCE = "mybatis-config.xml";

    /**
     * 每个测试执行前确认数据库可用。
     */
    @BeforeEach
    void setUp() {
        assumeDatabaseReady();
    }

    /**
     * 验证 Mapper 代理能执行 selectOne。
     */
    @Test
    void shouldSelectOneByMapperProxy() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            Book book = mapper.selectById(1L);
            assertNotNull(book);
            assertEquals(1L, book.getId());
            assertNotNull(book.getTitle());
        }
    }

    /**
     * 验证 Mapper 代理能执行 selectList。
     */
    @Test
    void shouldSelectListByMapperProxy() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            List<Book> books = mapper.selectByStatus("published");
            assertFalse(books.isEmpty());
            assertEquals("published", books.get(0).getStatus());
        }
    }

    /**
     * 验证 JavaBean 参数能绑定到 SQL 占位符。
     */
    @Test
    void shouldBindBeanParameterProperties() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        BookCondition condition = new BookCondition();
        condition.setStatus("published");
        condition.setLimit(3);
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            List<Book> books = mapper.selectByCondition(condition);
            assertEquals(3, books.size());
        }
    }

    /**
     * 验证 SqlSession 原生 selectOne API。
     */
    @Test
    void shouldSelectOneBySqlSessionApi() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            Book book = sqlSession.selectOne("com.example.minimybatis.test.fixture.BookMapper.selectById", 1L);
            assertNotNull(book);
            assertEquals(1L, book.getId());
        }
    }

    /**
     * 构建 SqlSessionFactory。
     *
     * @return SqlSessionFactory
     */
    private SqlSessionFactory buildSqlSessionFactory() {
        InputStream inputStream = Resources.getResourceAsStream(CONFIG_RESOURCE);
        return new SqlSessionFactoryBuilder().build(inputStream);
    }

    /**
     * 确认本地 library_system 数据库已经准备好。
     */
    private void assumeDatabaseReady() {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/library_system?useUnicode=true&characterEncoding=utf8&useSSL=false",
                "root",
                "123456"
        );
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM book")) {
            resultSet.next();
            Assumptions.assumeTrue(resultSet.getLong(1) > 0, "library_system.book has no data");
        } catch (SQLException ex) {
            Assumptions.abort("library_system database is not ready: " + ex.getMessage());
        }
    }
}
