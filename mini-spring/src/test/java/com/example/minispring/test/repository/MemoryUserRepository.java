package com.example.minispring.test.repository;

import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.Primary;

/**
 * 内存版用户仓储实现。
 *
 * <p>这里显式指定 Bean 名称为 {@code userRepository}，
 * 用来演示 {@code @Component("beanName")} 和 {@code getBean(String)}。</p>
 *
 * <p>{@code @Primary} 表示：当容器按 {@code UserRepository} 类型查找，发现有多个实现类时，
 * 默认优先选择这个内存版实现。</p>
 */
@Component("userRepository")
@Primary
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
