package com.example.minimybatis.session;

import com.example.minimybatis.mapping.Configuration;

/**
 * 默认 SqlSessionFactory 实现。
 */
public class DefaultSqlSessionFactory implements SqlSessionFactory {
    /**
     * 全局配置信息。
     */
    private final Configuration configuration;

    /**
     * 创建默认 SqlSessionFactory。
     *
     * @param configuration 全局配置
     */
    public DefaultSqlSessionFactory(Configuration configuration) {
        this.configuration = configuration;
    }

    /**
     * 打开一个新的默认 SqlSession。
     *
     * @return SqlSession
     */
    @Override
    public SqlSession openSession() {
        return openSession(false);
    }

    /**
     * 打开一个新的默认 SqlSession，并指定是否自动提交事务。
     *
     * @param autoCommit 是否自动提交
     * @return SqlSession
     */
    @Override
    public SqlSession openSession(boolean autoCommit) {
        return new DefaultSqlSession(configuration, autoCommit);
    }

    /**
     * 获取解析完成后的全局配置对象。
     *
     * @return 全局配置对象
     */
    @Override
    public Configuration getConfiguration() {
        return configuration;
    }
}
