package com.example.minispring.test.repository;

/**
 * 用户仓储接口。
 *
 * <p>用接口是为了演示 {@code getBean(UserRepository.class)} 可以按接口类型获取实现类。</p>
 */
public interface UserRepository {
    /**
     * 根据用户 ID 查询用户名。
     *
     * @param userId 用户 ID
     * @return 用户名
     */
    String findNameById(long userId);
}
