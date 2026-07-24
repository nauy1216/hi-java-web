package com.example.minispring.test.service;

import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.Qualifier;
import com.example.minispring.test.repository.UserRepository;

/**
 * 演示 {@code @Qualifier} 的用户 Service。
 *
 * <p>项目里同时存在内存版和 MySQL 版两个 {@code UserRepository}。
 * 这个 Service 在构造器参数上使用 {@code @Qualifier("mysqlUserRepository")}，
 * 明确要求容器注入 MySQL 版实现。</p>
 */
@Component
public class QualifiedUserService {
    private final UserRepository userRepository;

    /**
     * 构造器注入，并通过 {@code @Qualifier} 指定 Bean 名称。
     *
     * @param userRepository 被指定为 mysqlUserRepository 的仓储实现
     */
    public QualifiedUserService(@Qualifier("mysqlUserRepository") UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 获取用户欢迎语。
     *
     * @param userId 用户 ID
     * @return 欢迎语
     */
    public String hello(long userId) {
        return "Qualified hello " + userRepository.findNameById(userId);
    }

    /**
     * 获取注入进来的仓储对象，方便测试确认实际注入的是哪个实现。
     *
     * @return UserRepository 依赖
     */
    public UserRepository getUserRepository() {
        return userRepository;
    }
}
