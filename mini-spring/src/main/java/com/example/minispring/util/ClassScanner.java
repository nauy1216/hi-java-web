package com.example.minispring.util;

import com.example.minispring.beans.BeansException;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

/**
 * Classpath 类扫描工具。
 *
 * <p>为了保持教学项目简单，当前只扫描文件系统中的 class 文件，
 * 适合 IDEA 和 Gradle 本地运行；暂不扫描 jar 包中的类。</p>
 */
public final class ClassScanner {
    /**
     * 工具类不需要创建实例。
     */
    private ClassScanner() {
        // 私有构造器防止外部 new 工具类。
    }

    /**
     * 扫描指定包下的所有类。
     *
     * @param basePackage 基础包名
     * @return 类列表
     */
    public static List<Class<?>> scan(String basePackage) {
        // Java 包名用点分隔，classpath 资源路径用斜杠分隔。
        String packagePath = basePackage.replace('.', '/');
        // 保存扫描到的 Class 对象。
        List<Class<?>> classes = new ArrayList<>();

        // 类加载和资源扫描都可能失败，所以统一捕获并包装异常。
        try {
            // 使用当前线程上下文 ClassLoader，适配 IDEA、Gradle 和 Web 容器运行环境。
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            // 获取包路径在 classpath 中对应的所有资源目录。
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            // 遍历所有资源目录。
            while (resources.hasMoreElements()) {
                // 取出当前资源 URL。
                URL resource = resources.nextElement();
                // 当前教学版只支持扫描文件系统目录，不扫描 jar 包。
                if (!"file".equals(resource.getProtocol())) {
                    // 非 file 协议资源跳过。
                    continue;
                }
                // URL 中可能包含中文或空格编码，需要先解码成真实文件路径。
                String rootPath = URLDecoder.decode(resource.getFile(), StandardCharsets.UTF_8);
                // 从当前目录开始递归扫描 class 文件。
                scanDirectory(basePackage, new File(rootPath), classes);
            }
            // 返回所有扫描到并加载成功的 Class。
            return classes;
        } catch (Exception ex) {
            // 扫描失败时包装基础包名，方便定位问题。
            throw new BeansException("Failed to scan package " + basePackage, ex);
        }
    }

    /**
     * 递归扫描目录中的 class 文件。
     *
     * @param packageName 当前包名
     * @param directory 当前目录
     * @param classes 扫描结果列表
     */
    private static void scanDirectory(String packageName, File directory, List<Class<?>> classes) {
        // 列出当前目录下的文件和子目录。
        File[] files = directory.listFiles();
        // 目录不存在或无权限读取时，listFiles 会返回 null。
        if (files == null) {
            // 无法读取就结束当前目录扫描。
            return;
        }

        // 遍历当前目录下的每一个文件。
        for (File file : files) {
            // 子目录代表 Java 子包。
            if (file.isDirectory()) {
                // 递归扫描子包，并把包名追加上子目录名。
                scanDirectory(packageName + "." + file.getName(), file, classes);
                // 子目录处理完后继续处理下一个文件。
                continue;
            }
            // 只处理编译后的 .class 文件。
            if (!file.getName().endsWith(".class")) {
                // 非 class 文件跳过。
                continue;
            }
            // 根据包名和文件名拼出完整类名。
            String className = packageName + "." + file.getName().replace(".class", "");
            // 加载 Class 并加入扫描结果。
            classes.add(loadClass(className));
        }
    }

    /**
     * 根据类名加载 Class。
     *
     * @param className 完整类名
     * @return Class 对象
     */
    private static Class<?> loadClass(String className) {
        // Class.forName 可能因为类不存在或初始化失败抛异常。
        try {
            // 根据完整类名加载 Class 对象。
            return Class.forName(className);
        } catch (ClassNotFoundException ex) {
            // 加载失败时包装类名，方便定位哪个 class 有问题。
            throw new BeansException("Failed to load class " + className, ex);
        }
    }
}
