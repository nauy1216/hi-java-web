package com.example.minimybatis.session;

import com.example.minimybatis.mapping.Configuration;

import java.util.List;

/**
 * mini-mybatis 的数据库会话接口。
 *
 * <p>SqlSession 是用户执行 SQL 的主要入口，它对应 MyBatis 中最常用的 SqlSession 概念。</p>
 */
public interface SqlSession extends AutoCloseable {
    /**
     * 查询单条记录。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @param <T> 返回值类型
     * @return 查询结果，查不到返回 null
     */
    <T> T selectOne(String statementId, Object parameter);

    /**
     * 查询多条记录。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @param <T> 列表元素类型
     * @return 查询结果列表
     */
    <T> List<T> selectList(String statementId, Object parameter);

    /**
     * 执行新增语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @return 影响行数
     */
    int insert(String statementId, Object parameter);

    /**
     * 执行修改语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @return 影响行数
     */
    int update(String statementId, Object parameter);

    /**
     * 执行删除语句。
     *
     * @param statementId SQL 映射 ID
     * @param parameter SQL 参数
     * @return 影响行数
     */
    int delete(String statementId, Object parameter);

    /**
     * 获取 Mapper 接口的代理对象。
     *
     * @param mapperType Mapper 接口类型
     * @param <T> Mapper 接口类型
     * @return Mapper 代理对象
     */
    <T> T getMapper(Class<T> mapperType);

    /**
     * 提交当前事务。
     */
    void commit();

    /**
     * 回滚当前事务。
     */
    void rollback();

    /**
     * 获取当前 SqlSession 使用的全局配置。
     *
     * @return 全局配置
     */
    Configuration getConfiguration();

    /**
     * 关闭当前 SqlSession 持有的数据库连接。
     */
    @Override
    void close();
}
