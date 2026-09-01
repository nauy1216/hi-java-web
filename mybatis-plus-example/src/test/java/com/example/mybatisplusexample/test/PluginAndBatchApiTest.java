package com.example.mybatisplusexample.test;

import com.baomidou.mybatisplus.core.batch.MybatisBatch;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.mybatisplusexample.factory.MybatisPlusFactory;
import com.example.mybatisplusexample.mapper.BookMapper;
import com.example.mybatisplusexample.mapper.LearningUserMapper;
import com.example.mybatisplusexample.model.Book;
import com.example.mybatisplusexample.model.LearningUser;
import org.apache.ibatis.executor.BatchResult;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 乐观锁、防全表更新、批处理与事务 API。
 */
class PluginAndBatchApiTest {
    private boolean learningTableReady;

    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeLearningTableReady();
        learningTableReady = true;
        TestDatabaseSupport.deleteTestUsers();
    }

    @AfterEach
    void tearDown() {
        if (learningTableReady) {
            TestDatabaseSupport.deleteTestUsers();
        }
    }

    @Test
    void shouldRejectStaleVersionWithOptimisticLock() {
        LearningUser user = LearningUserCrudTest.newUser("version", 28);
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            sqlSession.getMapper(LearningUserMapper.class).insert(user);
        }

        LearningUser firstCopy;
        LearningUser staleCopy;
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            firstCopy = sqlSession.getMapper(LearningUserMapper.class).selectById(user.getId());
        }
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            staleCopy = sqlSession.getMapper(LearningUserMapper.class).selectById(user.getId());
        }

        firstCopy.setDisplayName("第一次更新");
        staleCopy.setDisplayName("过期版本更新");
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
            assertEquals(1, mapper.updateById(firstCopy));
            assertEquals(0, mapper.updateById(staleCopy));
            assertEquals("第一次更新", mapper.selectById(user.getId()).getDisplayName());
        }
    }

    @Test
    void shouldBlockFullTableUpdate() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            assertThrows(RuntimeException.class, () -> mapper.update(
                    Wrappers.<Book>lambdaUpdate().set(Book::getStatus, "published")
            ));
        }
    }

    @Test
    void shouldInsertWithMybatisBatchApi() {
        List<LearningUser> users = List.of(
                LearningUserCrudTest.newUser("batch_1", 21),
                LearningUserCrudTest.newUser("batch_2", 22),
                LearningUserCrudTest.newUser("batch_3", 23)
        );
        MybatisBatch.Method<LearningUser> method = new MybatisBatch.Method<>(LearningUserMapper.class);
        List<BatchResult> results = new MybatisBatch<>(
                MybatisPlusFactory.getSqlSessionFactory(), users, 2
        ).execute(method.insert());

        assertFalse(results.isEmpty());
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            long count = sqlSession.getMapper(LearningUserMapper.class).selectCount(
                    Wrappers.<LearningUser>lambdaQuery()
                            .likeRight(LearningUser::getUsername, TestDatabaseSupport.USERNAME_PREFIX + "batch_")
            );
            assertEquals(3, count);
        }
    }

    @Test
    void shouldCommitAndRollbackWithTransactionTemplate() {
        Long committedId = MybatisPlusFactory.executeInTransaction(sqlSession -> {
            LearningUser user = LearningUserCrudTest.newUser("tx_commit", 26);
            sqlSession.getMapper(LearningUserMapper.class).insert(user);
            return user.getId();
        });
        assertNotNull(committedId);

        assertThrows(RuntimeException.class, () -> MybatisPlusFactory.executeInTransaction(sqlSession -> {
            LearningUser user = LearningUserCrudTest.newUser("tx_rollback", 27);
            sqlSession.getMapper(LearningUserMapper.class).insert(user);
            throw new RuntimeException("模拟业务失败");
        }));

        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
            assertNotNull(mapper.selectById(committedId));
            assertEquals(0, mapper.selectCount(Wrappers.<LearningUser>lambdaQuery()
                    .eq(LearningUser::getUsername, TestDatabaseSupport.USERNAME_PREFIX + "tx_rollback")));
        }
    }
}
