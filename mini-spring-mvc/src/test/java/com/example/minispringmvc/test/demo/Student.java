package com.example.minispringmvc.test.demo;

/**
 * 学生示例模型。
 *
 * <p>这里用简单 Java 对象模拟数据库表记录。后续真正接 JDBC 时，
 * Repository 只需要把数据库查询结果组装成这个对象即可。</p>
 */
public class Student {
    private final Integer id;
    private final String name;
    private final Integer age;
    private final String className;

    /**
     * 创建学生。
     *
     * @param id 主键 ID
     * @param name 姓名
     * @param age 年龄
     * @param className 班级
     */
    public Student(Integer id, String name, Integer age, String className) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.className = className;
    }

    /**
     * 转成简化文本响应。
     *
     * @return 文本
     */
    public String toResponseText() {
        return id + "," + name + "," + age + "," + className;
    }
}
