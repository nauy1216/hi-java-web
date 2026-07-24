package com.example.minispring.test.event;

import com.example.minispring.context.event.ApplicationEvent;

/**
 * 用户创建事件。
 *
 * <p>这个事件表示“某个用户已经创建成功”。事件里只保存事件相关的数据，
 * 不直接发送消息、写日志或做其他业务处理。</p>
 */
public class UserCreatedEvent extends ApplicationEvent {
    private final long userId;
    private final String username;

    /**
     * 创建用户创建事件。
     *
     * @param source 事件源，通常是发布事件的业务对象
     * @param userId 用户 ID
     * @param username 用户名
     */
    public UserCreatedEvent(Object source, long userId, String username) {
        super(source);
        this.userId = userId;
        this.username = username;
    }

    /**
     * 获取用户 ID。
     *
     * @return 用户 ID
     */
    public long getUserId() {
        return userId;
    }

    /**
     * 获取用户名。
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }
}
