package com.example.minispring.demo.repository;

import com.example.minispring.annotation.Component;

/**
 * 示例 Repository。
 */
@Component
public class UserRepository {
    /**
     * 根据用户 ID 查询用户名。
     *
     * @param userId 用户 ID
     * @return 用户名
     */
    public String findNameById(long userId) {
        return "user-" + userId;
    }
}
