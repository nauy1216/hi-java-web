package com.example.xxljobexample.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 创建 XXL-JOB 执行器 Bean。
 *
 * <p>执行器负责两件事：启动一个接收调度请求的内嵌服务，以及定期向
 * XXL-JOB Admin 注册自己的地址。Admin 后续会根据注册地址回调具体任务。</p>
 */
@Configuration
public class XxlJobExecutorConfig {

    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.admin.access-token}")
    private String accessToken;

    @Value("${xxl.job.admin.timeout:3}")
    private int timeout;

    @Value("${xxl.job.executor.enabled:true}")
    private boolean enabled;

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${xxl.job.executor.address:}")
    private String address;

    @Value("${xxl.job.executor.ip:}")
    private String ip;

    @Value("${xxl.job.executor.port:9999}")
    private int port;

    @Value("${xxl.job.executor.logpath:./logs/xxl-job}")
    private String logPath;

    @Value("${xxl.job.executor.log-retention-days:30}")
    private int logRetentionDays;

    /**
     * 返回由 Spring 管理生命周期的执行器。
     */
    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(adminAddresses);
        executor.setAccessToken(accessToken);
        executor.setTimeout(timeout);
        executor.setEnabled(enabled);
        executor.setAppname(appname);
        executor.setAddress(address);
        executor.setIp(ip);
        executor.setPort(port);
        executor.setLogPath(logPath);
        executor.setLogRetentionDays(logRetentionDays);
        return executor;
    }
}
