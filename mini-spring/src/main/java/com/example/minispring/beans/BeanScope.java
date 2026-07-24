package com.example.minispring.beans;

/**
 * Bean 作用域常量。
 */
public final class BeanScope {
    public static final String SINGLETON = "singleton";
    public static final String PROTOTYPE = "prototype";

    /**
     * 常量类不需要创建实例。
     */
    private BeanScope() {
    }
}
