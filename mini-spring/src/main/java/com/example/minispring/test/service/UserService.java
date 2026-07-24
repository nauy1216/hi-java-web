package com.example.minispring.test.service;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.PostConstruct;
import com.example.minispring.test.repository.UserRepository;

/**
 * 用户 Service。
 *
 * <p>这个类演示 {@code @Component}、{@code @Autowired} 和 {@code @PostConstruct}。</p>
 */
@Component
public class UserService {
    private final UserRepository userRepository;

    @Autowired
    private AppInfoService appInfoService;

    private boolean initialized;

    /**
     * 构造器注入 UserRepository。
     *
     * @param userRepository 用户仓储依赖
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 初始化回调。
     */
    @PostConstruct
    public void init() {
        initialized = true;
        System.out.println("[test] UserService @PostConstruct");
    }

    /**
     * 获取用户欢迎语。
     *
     * @param userId 用户 ID
     * @return 欢迎语
     */
    public String hello(long userId) {
        String name = userRepository.findNameById(userId);
        return "Hello " + name + " from " + appInfoService.getAppName()
                + " " + appInfoService.getAppVersion();
    }

    /**
     * 判断 {@code @PostConstruct} 是否已经执行。
     *
     * @return 已执行返回 true
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * 获取注入进来的 UserRepository。
     *
     * @return UserRepository 依赖
     */
    public UserRepository getUserRepository() {
        return userRepository;
    }

    /**
     * 获取注入进来的 AppInfoService。
     *
     * @return AppInfoService 依赖
     */
    public AppInfoService getAppInfoService() {
        return appInfoService;
    }
}
