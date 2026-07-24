package com.example.minispring.test.repository;

import com.example.minispring.annotation.Component;

/**
 * MySQL 版用户仓储实现。
 *
 * <p>这个类不真的连接数据库，只是作为第二个 {@code UserRepository} 实现，
 * 用来演示“同一个接口有多个 Bean 候选”时如何使用 {@code @Qualifier} 指定依赖。</p>
 */
@Component("mysqlUserRepository")
public class MysqlUserRepository implements UserRepository {
    /**
     * 根据用户 ID 查询用户名。
     *
     * @param userId 用户 ID
     * @return 带 mysql 前缀的用户名，方便测试区分具体注入的是哪个实现
     */
    @Override
    public String findNameById(long userId) {
        return "mysql-user-" + userId;
    }
}
