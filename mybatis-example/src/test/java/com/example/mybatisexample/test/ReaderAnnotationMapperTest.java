package com.example.mybatisexample.test;

import com.example.mybatisexample.factory.MyBatisSqlSessionFactory;
import com.example.mybatisexample.mapper.ReaderAnnotationMapper;
import com.example.mybatisexample.model.Reader;
import org.apache.ibatis.session.SqlSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 注解 Mapper 集成测试。
 */
class ReaderAnnotationMapperTest {
    /**
     * 每个测试执行前确认数据库可用。
     */
    @BeforeEach
    void setUp() {
        TestDatabaseSupport.assumeDatabaseReady();
    }

    /**
     * 测试注解 Mapper 查询单条记录和列表。
     */
    @Test
    void shouldQueryReadersByAnnotationMapper() {
        try (SqlSession sqlSession = MyBatisSqlSessionFactory.openSession()) {
            ReaderAnnotationMapper mapper = sqlSession.getMapper(ReaderAnnotationMapper.class);
            Reader reader = mapper.selectFirstActiveReader();
            long activeReaderCount = mapper.countActiveReaders();
            List<Reader> readers = mapper.selectActiveReaders();
            assertNotNull(reader);
            assertTrue(activeReaderCount > 0);
            assertFalse(readers.isEmpty());
        }
    }
}
