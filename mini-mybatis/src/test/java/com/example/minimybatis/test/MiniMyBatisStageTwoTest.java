package com.example.minimybatis.test;

import com.example.minimybatis.builder.SqlSessionFactoryBuilder;
import com.example.minimybatis.builder.SqlSourceParser;
import com.example.minimybatis.io.Resources;
import com.example.minimybatis.mapping.BoundSql;
import com.example.minimybatis.mapping.Configuration;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.mapping.ResultMap;
import com.example.minimybatis.mapping.SqlCommandType;
import com.example.minimybatis.session.SqlSessionFactory;
import com.example.minimybatis.test.fixture.Book;
import com.example.minimybatis.test.fixture.BookMapper;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 阶段 2：Mapper XML 能力测试。
 */
class MiniMyBatisStageTwoTest {
    /**
     * 测试配置文件路径。
     */
    private static final String CONFIG_RESOURCE = "mybatis-config.xml";

    /**
     * 测试 Mapper 命名空间。
     */
    private static final String NAMESPACE = "com.example.minimybatis.test.fixture.BookMapper";

    /**
     * 验证 resultMap 会被解析并注册到 Configuration 中。
     */
    @Test
    void shouldParseResultMap() {
        Configuration configuration = buildConfiguration();
        ResultMap resultMap = configuration.getResultMap(NAMESPACE + ".BookResultMap");
        assertNotNull(resultMap);
        assertEquals(NAMESPACE + ".BookResultMap", resultMap.getId());
        assertEquals(Book.class, resultMap.getType());
        assertEquals(7, resultMap.getResultMappings().size());
        assertEquals("id", resultMap.getResultMappings().get(0).getColumn());
        assertEquals("id", resultMap.getResultMappings().get(0).getProperty());
        assertEquals(true, resultMap.getResultMappings().get(0).isId());
    }

    /**
     * 验证 select 节点会被解析成包含命名空间、参数类型、返回类型和 resultMap 的 MappedStatement。
     */
    @Test
    void shouldParseSelectMappedStatementWithResultMap() {
        Configuration configuration = buildConfiguration();
        MappedStatement mappedStatement = configuration.getMappedStatement(NAMESPACE + ".selectById");
        assertEquals(NAMESPACE, mappedStatement.getNamespace());
        assertEquals("selectById", mappedStatement.getId());
        assertEquals(NAMESPACE + ".selectById", mappedStatement.getStatementId());
        assertEquals(SqlCommandType.SELECT, mappedStatement.getSqlCommandType());
        assertEquals(Long.class, mappedStatement.getParameterType());
        assertEquals(Book.class, mappedStatement.getResultType());
        assertNotNull(mappedStatement.getResultMap());
    }

    /**
     * 验证 insert 节点会被解析成 INSERT 类型的 MappedStatement。
     */
    @Test
    void shouldParseInsertMappedStatement() {
        Configuration configuration = buildConfiguration();
        MappedStatement mappedStatement = configuration.getMappedStatement(NAMESPACE + ".insert");
        assertEquals(SqlCommandType.INSERT, mappedStatement.getSqlCommandType());
        assertEquals(Book.class, mappedStatement.getParameterType());
        assertNull(mappedStatement.getResultType());
        assertNull(mappedStatement.getResultMap());
        assertEquals(true, mappedStatement.isUseGeneratedKeys());
        assertEquals("id", mappedStatement.getKeyProperty());
        assertEquals("id", mappedStatement.getKeyColumn());
    }

    /**
     * 验证 update 节点会被解析成 UPDATE 类型的 MappedStatement。
     */
    @Test
    void shouldParseUpdateMappedStatement() {
        Configuration configuration = buildConfiguration();
        MappedStatement mappedStatement = configuration.getMappedStatement(NAMESPACE + ".updateTitleById");
        assertEquals(SqlCommandType.UPDATE, mappedStatement.getSqlCommandType());
        assertEquals(Book.class, mappedStatement.getParameterType());
        assertNull(mappedStatement.getResultType());
    }

    /**
     * 验证 delete 节点会被解析成 DELETE 类型的 MappedStatement。
     */
    @Test
    void shouldParseDeleteMappedStatement() {
        Configuration configuration = buildConfiguration();
        MappedStatement mappedStatement = configuration.getMappedStatement(NAMESPACE + ".deleteById");
        assertEquals(SqlCommandType.DELETE, mappedStatement.getSqlCommandType());
        assertEquals(Long.class, mappedStatement.getParameterType());
        assertNull(mappedStatement.getResultType());
    }

    /**
     * 验证 #{param} 会解析成 JDBC ?，并保存参数顺序。
     */
    @Test
    void shouldParseParameterMappingsWithIndex() {
        Configuration configuration = buildConfiguration();
        MappedStatement mappedStatement = configuration.getMappedStatement(NAMESPACE + ".insert");
        BoundSql boundSql = new SqlSourceParser().parse(mappedStatement.getSql());
        assertEquals(6, boundSql.getParameterMappings().size());
        assertEquals(1, boundSql.getParameterMappings().get(0).getIndex());
        assertEquals("isbn", boundSql.getParameterMappings().get(0).getPropertyName());
        assertEquals(6, boundSql.getParameterMappings().get(5).getIndex());
        assertEquals("status", boundSql.getParameterMappings().get(5).getPropertyName());
    }

    /**
     * 构建 Configuration，方便测试观察 XML 解析后的内存对象。
     *
     * @return 全局配置对象
     */
    private Configuration buildConfiguration() {
        InputStream inputStream = Resources.getResourceAsStream(CONFIG_RESOURCE);
        SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
        return sqlSessionFactory.getConfiguration();
    }
}
