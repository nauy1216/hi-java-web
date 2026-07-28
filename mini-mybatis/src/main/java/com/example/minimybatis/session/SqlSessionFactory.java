package com.example.minimybatis.session;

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
}
