package com.example.xxljobexample.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 提供只读的本机检查接口，帮助初学者确认 Spring Boot 已启动。
 */
@RestController
public class DemoController {

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${server.port}")
    private int serverPort;

    /**
     * 该接口不会直接调用任务处理器，任务仍应从 XXL-JOB Admin 触发。
     */
    @GetMapping("/demo/status")
    public Map<String, Object> status() {
        return Map.of(
                "application", "xxl-job-example",
                "executorAppName", appname,
                "serverPort", serverPort,
                "message", "Spring Boot 执行器已启动，请到 XXL-JOB Admin 创建任务"
        );
    }
}
