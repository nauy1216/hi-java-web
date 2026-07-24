package com.example.minispring.test.service;

import com.example.minispring.annotation.Autowired;
import com.example.minispring.annotation.Component;
import com.example.minispring.annotation.Value;
import com.example.minispring.context.env.ConversionService;
import com.example.minispring.context.env.Environment;

/**
 * Environment 和 ConversionService 演示 Service。
 *
 * <p>这个类集中演示 {@code @Value} 可以注入多种目标类型，
 * 并演示业务 Bean 也可以直接注入 {@link Environment} 和 {@link ConversionService}。</p>
 */
@Component
public class EnvironmentDemoService {
    @Value("${server.port}")
    private int serverPort;

    @Value("${feature.enabled}")
    private boolean featureEnabled;

    @Value("${timeout.millis}")
    private long timeoutMillis;

    @Value("${sample.rate}")
    private double sampleRate;

    @Value("${app.mode}")
    private AppMode appMode;

    @Value("${missing.message:hello-default}")
    private String defaultMessage;

    @Autowired
    private Environment environment;

    @Autowired
    private ConversionService conversionService;

    /**
     * 获取服务端口。
     *
     * @return 服务端口
     */
    public int getServerPort() {
        return serverPort;
    }

    /**
     * 判断功能开关是否开启。
     *
     * @return 开启返回 true
     */
    public boolean isFeatureEnabled() {
        return featureEnabled;
    }

    /**
     * 获取超时时间。
     *
     * @return 超时时间，单位毫秒
     */
    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    /**
     * 获取采样比例。
     *
     * @return 采样比例
     */
    public double getSampleRate() {
        return sampleRate;
    }

    /**
     * 获取应用模式。
     *
     * @return 应用模式
     */
    public AppMode getAppMode() {
        return appMode;
    }

    /**
     * 获取默认消息。
     *
     * @return 默认消息
     */
    public String getDefaultMessage() {
        return defaultMessage;
    }

    /**
     * 获取注入的 Environment。
     *
     * @return Environment
     */
    public Environment getEnvironment() {
        return environment;
    }

    /**
     * 获取注入的 ConversionService。
     *
     * @return ConversionService
     */
    public ConversionService getConversionService() {
        return conversionService;
    }
}
