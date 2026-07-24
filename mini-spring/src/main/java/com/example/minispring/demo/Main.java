package com.example.minispring.demo;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispring.context.ApplicationContext;
import com.example.minispring.demo.config.AppConfig;
import com.example.minispring.demo.service.UserService;

/**
 * mini-spring 演示入口。
 */
public final class Main {
    /**
     * 工具入口类不需要创建实例。
     */
    private Main() {
    }

    /**
     * 启动 mini-spring 容器并获取 Bean。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        UserService userService = context.getBean(UserService.class);
        System.out.println(userService.hello(1001L));
    }
}
