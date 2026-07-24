package com.example.minispringmvcexample.model;

/**
 * 创建学生请求模型。
 *
 * <p>当前 mini-spring-mvc 的 {@code @RequestBody} 只支持读取原始字符串，
 * 还不能自动把 JSON 转换成 Java 对象。因此 Controller 会接收原始 body，
 * Service 再用非常简单的规则解析这个请求对象。</p>
 */
public class StudentCreateRequest {
    private final String name;
    private final Integer age;
    private final String className;

    /**
     * 创建学生请求。
     *
     * @param name 姓名
     * @param age 年龄
     * @param className 班级
     */
    public StudentCreateRequest(String name, Integer age, String className) {
        this.name = name;
        this.age = age;
        this.className = className;
    }

    /**
     * 获取姓名。
     *
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 获取年龄。
     *
     * @return 年龄
     */
    public Integer getAge() {
        return age;
    }

    /**
     * 获取班级。
     *
     * @return 班级
     */
    public String getClassName() {
        return className;
    }
}
