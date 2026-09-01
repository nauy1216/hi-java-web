package com.example.xxljobexample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * XXL-JOB Spring Boot 学习示例的启动入口。
 */
@SpringBootApplication
public class XxlJobExampleApplication {

    /**
     * 启动 Spring 容器，同时创建 XXL-JOB 执行器。
     */
    public static void main(String[] args) {
        SpringApplication.run(XxlJobExampleApplication.class, args);
    }
}
