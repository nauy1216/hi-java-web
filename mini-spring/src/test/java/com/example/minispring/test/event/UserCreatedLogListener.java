package com.example.minispring.test.event;

import com.example.minispring.annotation.Component;
import com.example.minispring.context.event.ApplicationListener;

/**
 * 用户创建日志监听器。
 *
 * <p>这个监听器只关心 {@link UserCreatedEvent}。当业务代码发布用户创建事件时，
 * 容器会自动调用 {@link #onApplicationEvent(UserCreatedEvent)}。</p>
 */
@Component
public class UserCreatedLogListener implements ApplicationListener<UserCreatedEvent> {
    private int eventCount;
    private long lastUserId;
    private String lastUsername;

    /**
     * 处理用户创建事件。
     *
     * @param event 用户创建事件
     */
    @Override
    public void onApplicationEvent(UserCreatedEvent event) {
        eventCount++;
        lastUserId = event.getUserId();
        lastUsername = event.getUsername();
        System.out.println("[event] user created, userId=" + lastUserId + ", username=" + lastUsername);
    }

    /**
     * 获取收到的事件次数。
     *
     * @return 事件次数
     */
    public int getEventCount() {
        return eventCount;
    }

    /**
     * 获取最后一次收到的用户 ID。
     *
     * @return 用户 ID
     */
    public long getLastUserId() {
        return lastUserId;
    }

    /**
     * 获取最后一次收到的用户名。
     *
     * @return 用户名
     */
    public String getLastUsername() {
        return lastUsername;
    }
}
