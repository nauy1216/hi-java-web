package com.example.minispring.test;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispring.context.ApplicationContext;
import com.example.minispring.test.config.AppConfig;
import com.example.minispring.test.helpers.MiniSpringFeatureTests;

/**
 * mini-spring 功能覆盖测试入口。
 */
public final class Main {
    /**
     * 工具入口类不需要创建实例。
     */
    private Main() {
    }

    /**
     * 启动容器，并覆盖演示当前 mini-spring 已实现的所有功能。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        MiniSpringFeatureTests.runAll(context);
    }
}
