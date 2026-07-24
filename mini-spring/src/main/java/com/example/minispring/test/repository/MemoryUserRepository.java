package com.example.minispring.test.repository;

import com.example.minispring.annotation.Component;

/**
 * 内存版用户仓储实现。
 *
 * <p>这里显式指定 Bean 名称为 {@code userRepository}，
 * 用来演示 {@code @Component("beanName")} 和 {@code getBean(String)}。</p>
 */
@Component("userRepository")
public class MemoryUserRepository implements UserRepository {
    /**
     * 根据用户 ID 查询用户名。
     *
     * @param userId 用户 ID
     * @return 用户名
     */
    @Override
    public String findNameById(long userId) {
        return "user-" + userId;
    }
}
