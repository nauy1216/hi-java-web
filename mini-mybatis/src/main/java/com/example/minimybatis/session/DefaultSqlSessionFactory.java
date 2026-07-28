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
        return new DefaultSqlSession(configuration);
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
