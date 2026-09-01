package com.example.mybatisplusexample.test;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.mybatisplusexample.factory.MybatisPlusFactory;
import com.example.mybatisplusexample.mapper.LearningUserMapper;
import com.example.mybatisplusexample.model.LearningUser;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BaseMapper 写操作、自动填充和逻辑删除 API。
 */
class LearningUserCrudTest {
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
    void shouldInsertSelectAndUpdateById() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
            LearningUser user = newUser("crud", 20);

            assertEquals(1, mapper.insert(user));
            assertNotNull(user.getId());
            assertNotNull(user.getCreatedAt());
            assertNotNull(user.getUpdatedAt());
            assertEquals(0, user.getVersion());
            assertEquals(0, user.getDeleted());

            user.setDisplayName("更新后的名称");
            user.setAge(21);
            assertEquals(1, mapper.updateById(user));
            assertEquals("更新后的名称", mapper.selectById(user.getId()).getDisplayName());
        }
    }

    @Test
    void shouldUpdateWithLambdaUpdateWrapper() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
            LearningUser user = newUser("wrapper_update", 25);
            mapper.insert(user);

            int rows = mapper.update(Wrappers.<LearningUser>lambdaUpdate()
                    .eq(LearningUser::getId, user.getId())
                    .set(LearningUser::getStatus, "disabled")
                    .set(LearningUser::getEmail, "updated@example.com"));

            assertEquals(1, rows);
            assertEquals("disabled", mapper.selectById(user.getId()).getStatus());
        }
    }

    @Test
    void shouldDeleteRowsLogically() {
        try (SqlSession sqlSession = MybatisPlusFactory.openSession(true)) {
            LearningUserMapper mapper = sqlSession.getMapper(LearningUserMapper.class);
            LearningUser first = newUser("delete_1", 30);
            LearningUser second = newUser("delete_2", 31);
            mapper.insert(first);
            mapper.insert(second);

            assertEquals(1, mapper.deleteById(first.getId()));
            assertNull(mapper.selectById(first.getId()));
            assertEquals(1, mapper.deleteByIds(List.of(second.getId())));
            assertTrue(mapper.selectList(Wrappers.<LearningUser>lambdaQuery()
                    .likeRight(LearningUser::getUsername, TestDatabaseSupport.USERNAME_PREFIX + "delete_"))
                    .isEmpty());
        }
    }

    static LearningUser newUser(String suffix, int age) {
        LearningUser user = new LearningUser();
        user.setUsername(TestDatabaseSupport.USERNAME_PREFIX + suffix);
        user.setDisplayName("MyBatis-Plus 学习用户 " + suffix);
        user.setAge(age);
        user.setEmail(suffix + "@example.com");
        user.setStatus("active");
        return user;
    }
}
