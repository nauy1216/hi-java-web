package com.example.mybatisplusexample.test;

import com.alibaba.druid.pool.DruidDataSource;
import com.example.mybatisplusexample.factory.MybatisPlusFactory;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Druid 和 SqlSessionFactory 基础用法。
 */
class DruidAndFactoryTest {
    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
    }

    @Test
    void shouldUseDruidDataSource() {
        DruidDataSource dataSource = MybatisPlusFactory.getDataSource();

        assertEquals("mybatis-plus-example-druid", dataSource.getName());
        assertEquals(8, dataSource.getMaxActive());
        assertEquals("SELECT 1", dataSource.getValidationQuery());
        assertTrue(dataSource.isTestWhileIdle());
    }

    @Test
    void shouldOpenSqlSession() {
        assertNotNull(MybatisPlusFactory.getSqlSessionFactory());
        try (SqlSession sqlSession = MybatisPlusFactory.openSession()) {
            assertNotNull(sqlSession.getConnection());
        }
    }
}
