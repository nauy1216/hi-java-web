package com.example.minimybatis.session;

import com.example.minimybatis.mapping.Configuration;

/**
 * mini-mybatis 的 SqlSession 工厂接口。
 *
 * <p>SqlSessionFactory 一般在应用启动时创建一次，之后每次数据库操作再打开新的 SqlSession。</p>
 */
public interface SqlSessionFactory {
    /**
     * 打开一个新的 SqlSession。
     *
     * @return SqlSession
     */
    SqlSession openSession();

    /**
     * 打开一个新的 SqlSession，并指定是否自动提交事务。
     *
     * @param autoCommit 是否自动提交
     * @return SqlSession
     */
    SqlSession openSession(boolean autoCommit);

    /**
     * 获取解析完成后的全局配置对象。
     *
     * @return 全局配置对象
     */
    Configuration getConfiguration();
}
