package com.example.minimybatis.test;

import com.example.minimybatis.builder.SqlSessionFactoryBuilder;
import com.example.minimybatis.io.Resources;
import com.example.minimybatis.session.SqlSession;
import com.example.minimybatis.session.SqlSessionFactory;
import com.example.minimybatis.test.fixture.Book;
import com.example.minimybatis.test.fixture.BookMapper;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 阶段 3：增删改查和事务测试。
 */
class MiniMyBatisStageThreeTest {
    /**
     * 测试配置文件路径。
     */
    private static final String CONFIG_RESOURCE = "mybatis-config.xml";

    /**
     * 测试 Mapper 命名空间。
     */
    private static final String NAMESPACE = "com.example.minimybatis.test.fixture.BookMapper";

    /**
     * 每个测试执行前确认数据库可用。
     */
    @BeforeEach
    void setUp() {
        assumeDatabaseReady();
    }

    /**
     * 验证 SqlSession 原生 API 可以执行 insert、update、delete，并且 rollback 后数据不会提交。
     */
    @Test
    void shouldExecuteCrudBySqlSessionApiAndRollbackTransaction() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        Book book = newBook("sql-session");
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            int insertRows = sqlSession.insert(NAMESPACE + ".insert", book);
            assertEquals(1, insertRows);
            assertNotNull(book.getId());

            Book insertedBook = sqlSession.selectOne(NAMESPACE + ".selectById", book.getId());
            assertEquals(book.getTitle(), insertedBook.getTitle());

            book.setTitle("mini-mybatis rollback title");
            int updateRows = sqlSession.update(NAMESPACE + ".updateTitleById", book);
            assertEquals(1, updateRows);

            Book updatedBook = sqlSession.selectOne(NAMESPACE + ".selectById", book.getId());
            assertEquals("mini-mybatis rollback title", updatedBook.getTitle());

            int deleteRows = sqlSession.delete(NAMESPACE + ".deleteById", book.getId());
            assertEquals(1, deleteRows);
            assertNull(sqlSession.selectOne(NAMESPACE + ".selectById", book.getId()));

            sqlSession.rollback();
        }
        try (SqlSession sqlSession = sqlSessionFactory.openSession(true)) {
            assertNull(sqlSession.selectOne(NAMESPACE + ".selectById", book.getId()));
        }
    }

    /**
     * 验证 Mapper 代理可以根据 XML 中的 SQL 类型自动分发到 insert、update、delete。
     */
    @Test
    void shouldExecuteCrudByMapperProxyAndCommitTransaction() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        Book book = newBook("mapper-proxy");
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            assertEquals(1, mapper.insert(book));
            assertNotNull(book.getId());

            book.setTitle("mini-mybatis committed title");
            assertEquals(1, mapper.updateTitleById(book));

            Book updatedBook = mapper.selectById(book.getId());
            assertEquals("mini-mybatis committed title", updatedBook.getTitle());

            sqlSession.commit();
        }
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            Book committedBook = mapper.selectById(book.getId());
            assertNotNull(committedBook);
            assertEquals("mini-mybatis committed title", committedBook.getTitle());
            assertEquals(1, mapper.deleteById(book.getId()));
            sqlSession.commit();
        }
    }

    /**
     * 验证 openSession(true) 会开启自动提交。
     */
    @Test
    void shouldAutoCommitWhenOpenSessionWithTrue() {
        SqlSessionFactory sqlSessionFactory = buildSqlSessionFactory();
        Book book = newBook("auto-commit");
        try (SqlSession sqlSession = sqlSessionFactory.openSession(true)) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            assertEquals(1, mapper.insert(book));
            assertNotNull(book.getId());
        }
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            assertNotNull(mapper.selectById(book.getId()));
            assertEquals(1, mapper.deleteById(book.getId()));
            sqlSession.commit();
        }
    }

    /**
     * 创建测试图书对象。
     *
     * @param scene 测试场景名
     * @return 图书对象
     */
    private Book newBook(String scene) {
        Book book = new Book();
        book.setIsbn("MM-" + scene + "-" + (System.nanoTime() % 1000000));
        book.setTitle("mini-mybatis " + scene);
        book.setCategoryId(1L);
        book.setPublisherId(1L);
        book.setPrice(new BigDecimal("39.90"));
        book.setStatus("published");
        return book;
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
             ResultSet categoryResultSet = statement.executeQuery("SELECT COUNT(*) FROM book_category WHERE id = 1")) {
            categoryResultSet.next();
            Assumptions.assumeTrue(categoryResultSet.getLong(1) > 0, "library_system.book_category id=1 is missing");
            try (ResultSet publisherResultSet = statement.executeQuery("SELECT COUNT(*) FROM publisher WHERE id = 1")) {
                publisherResultSet.next();
                Assumptions.assumeTrue(publisherResultSet.getLong(1) > 0, "library_system.publisher id=1 is missing");
            }
        } catch (SQLException ex) {
            Assumptions.abort("library_system database is not ready: " + ex.getMessage());
        }
    }
}
