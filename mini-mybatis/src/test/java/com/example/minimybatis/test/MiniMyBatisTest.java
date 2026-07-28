package com.example.minimybatis.test;

import com.example.minimybatis.MiniMyBatis;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * mini-mybatis 项目初始化测试。
 */
class MiniMyBatisTest {
    /**
     * 确认项目已经能被 Gradle 和 IDEA 正常识别。
     */
    @Test
    void shouldReturnProjectName() {
        assertEquals("mini-mybatis", MiniMyBatis.name());
    }
}
