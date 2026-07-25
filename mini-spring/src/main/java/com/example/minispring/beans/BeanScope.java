package com.example.minispring.beans;

/**
 * Bean 作用域常量。
 */
public final class BeanScope {
    // singleton 表示容器中只创建一个共享实例。
    public static final String SINGLETON = "singleton";
    // prototype 表示每次 getBean 都创建一个新实例。
    public static final String PROTOTYPE = "prototype";

    /**
     * 常量类不需要创建实例。
     */
    private BeanScope() {
        // 私有构造器防止外部 new 这个常量类。
    }
}
