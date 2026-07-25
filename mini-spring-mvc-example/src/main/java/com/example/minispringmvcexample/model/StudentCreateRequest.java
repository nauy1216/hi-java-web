package com.example.minispringmvcexample.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 创建学生请求模型。
 *
 * <p>当前 mini-spring-mvc 已经可以使用 Jackson 把 JSON 请求体自动绑定成这个对象。</p>
 */
// 创建学生接口的请求体对象，对应客户端提交的 JSON。
public class StudentCreateRequest {
    // 客户端提交的学生姓名。
    private final String name;
    // 客户端提交的学生年龄。
    private final Integer age;
    // 客户端提交的学生班级。
    private final String className;

    /**
     * 创建学生请求。
     *
     * @param name 姓名
     * @param age 年龄
     * @param className 班级
     */
    // 告诉 Jackson：反序列化 JSON 时使用这个构造器创建对象。
    @JsonCreator
    public StudentCreateRequest(@JsonProperty("name") String name,
                                @JsonProperty("age") Integer age,
                                @JsonProperty("className") String className) {
        // 把 JSON 中的 name 字段保存到对象字段。
        this.name = name;
        // 把 JSON 中的 age 字段保存到对象字段。
        this.age = age;
        // 把 JSON 中的 className 字段保存到对象字段。
        this.className = className;
    }

    /**
     * 获取姓名。
     *
     * @return 姓名
     */
    // 获取请求中的学生姓名，Service 校验和保存时会使用。
    public String getName() {
        // 返回学生姓名。
        return name;
    }

    /**
     * 获取年龄。
     *
     * @return 年龄
     */
    // 获取请求中的学生年龄。
    public Integer getAge() {
        // 返回学生年龄。
        return age;
    }

    /**
     * 获取班级。
     *
     * @return 班级
     */
    // 获取请求中的学生班级。
    public String getClassName() {
        // 返回学生班级。
        return className;
    }
}
