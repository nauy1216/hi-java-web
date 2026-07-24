package com.example.minispringmvcexample.model;

/**
 * 学生资源模型。
 *
 * <p>在 RESTful API 中，Student 可以理解为一个资源。
 * 当前示例使用内存 Repository 保存学生数据，后续可以替换为 JDBC / MyBatis / JPA。</p>
 */
public class Student {
    private final Integer id;
    private final String name;
    private final Integer age;
    private final String className;

    /**
     * 创建学生对象。
     *
     * @param id 学生 ID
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
     * 获取学生 ID。
     *
     * @return 学生 ID
     */
    public Integer getId() {
        return id;
    }
}
