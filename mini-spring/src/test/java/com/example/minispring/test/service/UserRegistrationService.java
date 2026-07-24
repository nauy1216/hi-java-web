package com.example.minispring.test.service;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;
import com.example.minispring.context.ApplicationContext;
import com.example.minispring.test.event.UserCreatedEvent;

/**
 * 用户注册服务。
 *
 * <p>这个类演示业务 Bean 如何通过注入 {@link ApplicationContext} 发布事件。
 * 业务主流程只负责发布“用户创建成功”这个事实，不直接依赖具体监听器。</p>
 */
@Component
public class UserRegistrationService {
    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 注册用户。
     *
     * @param userId 用户 ID
     * @param username 用户名
     */
    public void register(long userId, String username) {
        System.out.println("[test] UserRegistrationService register userId=" + userId);
        applicationContext.publishEvent(new UserCreatedEvent(this, userId, username));
    }

    /**
     * 获取注入进来的 ApplicationContext，方便测试验证容器自身也可以作为依赖注入。
     *
     * @return ApplicationContext
     */
    public ApplicationContext getApplicationContext() {
        return applicationContext;
    }
}
