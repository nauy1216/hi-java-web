package com.example.minimybatis.io;

import java.io.InputStream;

/**
 * 资源加载工具。
 *
 * <p>这个类模仿 MyBatis 官方的 {@code org.apache.ibatis.io.Resources}，
 * 让学习代码可以写成 {@code Resources.getResourceAsStream("xxx.xml")}。</p>
 */
public final class Resources {
    /**
     * 工具类不需要创建实例。
     */
    private Resources() {
    }

    /**
     * 从 classpath 中读取资源输入流。
     *
     * @param resource classpath 资源路径
     * @return 资源输入流
     */
    public static InputStream getResourceAsStream(String resource) {
        // 使用默认 ClassLoader 从 classpath 中读取资源。
        InputStream inputStream = getDefaultClassLoader().getResourceAsStream(resource);
        // 如果返回 null，说明 classpath 中没有这个文件。
        if (inputStream == null) {
            // 抛出异常，让调用方立刻知道资源路径写错了。
            throw new IllegalArgumentException("Resource not found: " + resource);
        }
        // 返回打开的输入流，调用方负责关闭。
        return inputStream;
    }

    /**
     * 获取默认 ClassLoader。
     *
     * @return ClassLoader
     */
    private static ClassLoader getDefaultClassLoader() {
        // 优先使用当前线程上下文 ClassLoader，这也是很多框架加载资源的常见方式。
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        // 如果线程上下文 ClassLoader 存在，就使用它。
        if (contextClassLoader != null) {
            // 返回线程上下文 ClassLoader。
            return contextClassLoader;
        }
        // 如果线程上下文 ClassLoader 不存在，就退回使用 Resources 自己的 ClassLoader。
        return Resources.class.getClassLoader();
    }
}
