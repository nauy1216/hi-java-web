package com.example.minispring.test.service;

import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.PostConstruct;
import com.example.minispring.annotation.Value;

/**
 * 应用信息 Service。
 *
 * <p>这个类演示 {@code @Value} 和 {@code @PostConstruct}。</p>
 */
@Component
public class AppInfoService {
    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    private boolean initialized;

    /**
     * 初始化回调。
     */
    @PostConstruct
    public void init() {
        initialized = true;
        System.out.println("[test] AppInfoService @PostConstruct, appName=" + appName
                + ", appVersion=" + appVersion);
    }

    /**
     * 获取应用名称。
     *
     * @return 应用名称
     */
    public String getAppName() {
        return appName;
    }

    /**
     * 获取应用版本。
     *
     * @return 应用版本
     */
    public String getAppVersion() {
        return appVersion;
    }

    /**
     * 判断 {@code @PostConstruct} 是否已经执行。
     *
     * @return 已执行返回 true
     */
    public boolean isInitialized() {
        return initialized;
    }
}
