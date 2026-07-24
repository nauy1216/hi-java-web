package com.example.minispring.test.service;

import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.PostConstruct;
import com.example.minispring.annotation.Scope;

import java.util.UUID;

/**
 * prototype 示例 Bean。
 *
 * <p>每次从容器获取它，都会创建一个新实例，并生成新的 requestId。</p>
 */
@Component
@Scope("prototype")
public class RequestIdGenerator {
    private String requestId;

    /**
     * 初始化时生成 requestId。
     */
    @PostConstruct
    public void init() {
        requestId = UUID.randomUUID().toString();
        System.out.println("[test] RequestIdGenerator @PostConstruct, requestId=" + requestId);
    }

    /**
     * 获取请求 ID。
     *
     * @return requestId
     */
    public String getRequestId() {
        return requestId;
    }
}
