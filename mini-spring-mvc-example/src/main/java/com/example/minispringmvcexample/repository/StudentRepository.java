package com.example.minispringmvcexample.repository;

import com.example.minispring.annotation.Component;
import com.example.minispringmvcexample.model.Student;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 学生 Repository。
 *
 * <p>Repository 负责数据访问。为了专注学习 Web RESTful API 开发，
 * 这里先用内存 Map 模拟数据库表。后续换成 JDBC 时，Controller 和 Service 基本不需要改。</p>
 */
@Component
public class StudentRepository {
    private final AtomicInteger idGenerator = new AtomicInteger(3);
    private final Map<Integer, Student> students = new LinkedHashMap<>();

    /**
     * 初始化几条演示数据。
     */
    public StudentRepository() {
        students.put(1, new Student(1, "Tom", 18, "Class A"));
        students.put(2, new Student(2, "Lucy", 19, "Class B"));
    }

    /**
     * 查询所有学生。
     *
     * @return 学生列表
     */
    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生，找不到返回 null
     */
    public Student findById(Integer id) {
        return students.get(id);
    }

    /**
     * 保存学生。
     *
     * @param name 姓名
     * @param age 年龄
     * @param className 班级
     * @return 保存后的学生
     */
    public Student save(String name, Integer age, String className) {
        Integer id = idGenerator.getAndIncrement();
        Student student = new Student(id, name, age, className);
        students.put(id, student);
        return student;
    }
}
