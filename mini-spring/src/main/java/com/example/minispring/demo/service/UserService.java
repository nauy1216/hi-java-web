package com.example.minispring.demo.service;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.PostConstruct;
import com.example.minispring.annotation.Value;
import com.example.minispring.demo.repository.UserRepository;

/**
 * 示例 Service。
 */
@Component
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Value("${app.name}")
    private String appName;

    /**
     * Bean 初始化回调。
     */
    @PostConstruct
    public void init() {
        System.out.println("UserService initialized, appName=" + appName);
    }

    /**
     * 获取用户欢迎语。
     *
     * @param userId 用户 ID
     * @return 欢迎语
     */
    public String hello(long userId) {
        String name = userRepository.findNameById(userId);
        return "Hello " + name + " from " + appName;
    }
}
