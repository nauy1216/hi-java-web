package com.example.mybatisexample.test;

import com.example.mybatisexample.factory.MyBatisSqlSessionFactory;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.Assumptions;

/**
 * 数据库测试辅助类。
 */
final class TestDatabaseSupport {
    /**
     * 工具类不需要创建实例。
     */
    private TestDatabaseSupport() {
    }

    /**
     * 确认测试数据库可用。
     */
    static void assumeDatabaseReady() {
        try {
            boolean canConnect = MyBatisSqlSessionFactory.canConnect();
            Assumptions.assumeTrue(canConnect, "library_system database is not ready");
            Long bookCount = MyBatisSqlSessionFactory.execute(sqlSession -> sqlSession.selectOne(
                    "com.example.mybatisexample.mapper.BookXmlMapper.countBookRowsForTest"
            ));
            Assumptions.assumeTrue(bookCount != null && bookCount > 0, "library_system.book has no data");
        } catch (RuntimeException ex) {
            Assumptions.abort("library_system database is not ready: " + ex.getMessage());
        }
    }

    /**
     * 删除测试图书。
     *
     * @param isbn 测试 ISBN
     */
    static void deleteBookByIsbn(String isbn) {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession(true)) {
            sqlSession.delete("com.example.mybatisexample.mapper.BookXmlMapper.deleteByIsbn", isbn);
        }
    }
}
