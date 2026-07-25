package com.example.minispringmvcexample.model;

/**
 * 学生资源模型。
 *
 * <p>在 RESTful API 中，Student 可以理解为一个资源。
 * 当前示例使用内存 Repository 保存学生数据，后续可以替换为 JDBC / MyBatis / JPA。</p>
 */
// 学生资源对象，会被 Jackson 序列化成 JSON 返回给客户端。
public class Student {
    // 学生唯一标识，模拟数据库主键。
    private final Integer id;
    // 学生姓名。
    private final String name;
    // 学生年龄。
    private final Integer age;
    // 学生所在班级名称。
    private final String className;

    /**
     * 创建学生对象。
     *
     * @param id 学生 ID
     * @param name 姓名
     * @param age 年龄
     * @param className 班级
     */
    // 创建一个完整学生对象。
    public Student(Integer id, String name, Integer age, String className) {
        // 保存学生 ID。
        this.id = id;
        // 保存学生姓名。
        this.name = name;
        // 保存学生年龄。
        this.age = age;
        // 保存学生班级。
        this.className = className;
    }

    /**
     * 获取学生 ID。
     *
     * @return 学生 ID
     */
    // 暴露 ID 读取方法，业务代码可以通过它识别学生。
    public Integer getId() {
        // 返回当前学生的 ID。
        return id;
    }
}
