package com.example.mybatisplusexample.test;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.mybatisplusexample.factory.MybatisPlusFactory;
import com.example.mybatisplusexample.mapper.BookMapper;
import com.example.mybatisplusexample.mapper.LearningUserMapper;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.Assumptions;

/**
 * 数据库集成测试的检查与清理工具。
 */
final class TestDatabaseSupport {
    static final String USERNAME_PREFIX = "mp_api_test_";

    private TestDatabaseSupport() {
    }

    static void assumeDatabaseReady() {
        try {
            Assumptions.assumeTrue(MybatisPlusFactory.canConnect(), "library_system database is not ready");
            try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
                long count = sqlSession.getMapper(BookMapper.class).selectCount(null);
                Assumptions.assumeTrue(count > 0, "library_system.book has no data");
            }
        } catch (RuntimeException ex) {
            Assumptions.abort("library_system database is not ready: " + ex.getMessage());
        }
    }

    static void assumeLearningTableReady() {
        assumeDatabaseReady();
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            sqlSession.getMapper(LearningUserMapper.class).selectCount(Wrappers.emptyWrapper());
        } catch (RuntimeException ex) {
            Assumptions.abort("run sql/01-create-mp-learning-user.sql first: " + ex.getMessage());
        }
    }

    static void deleteTestUsers() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            sqlSession.getMapper(LearningUserMapper.class)
                    .physicallyDeleteByUsernamePrefix(USERNAME_PREFIX);
        }
    }
}
