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
    }

    /**
     * 扫描指定包下的所有类。
     *
     * @param basePackage 基础包名
     * @return 类列表
     */
    public static List<Class<?>> scan(String basePackage) {
        String packagePath = basePackage.replace('.', '/');
        List<Class<?>> classes = new ArrayList<>();

        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if (!"file".equals(resource.getProtocol())) {
                    continue;
                }
                String rootPath = URLDecoder.decode(resource.getFile(), StandardCharsets.UTF_8);
                scanDirectory(basePackage, new File(rootPath), classes);
            }
            return classes;
        } catch (Exception ex) {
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
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(packageName + "." + file.getName(), file, classes);
                continue;
            }
            if (!file.getName().endsWith(".class")) {
                continue;
            }
            String className = packageName + "." + file.getName().replace(".class", "");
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
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ex) {
            throw new BeansException("Failed to load class " + className, ex);
        }
    }
}
