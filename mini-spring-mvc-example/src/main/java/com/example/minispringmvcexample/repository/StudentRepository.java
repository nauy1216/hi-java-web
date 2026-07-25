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
// 把 Repository 注册成 mini-spring Bean，Service 构造器才能注入它。
@Component
// 学生数据访问对象，当前用内存数据结构模拟数据库表。
public class StudentRepository {
    // 创建自增 ID 生成器，已有 1 和 2，所以新数据从 3 开始。
    private final AtomicInteger idGenerator = new AtomicInteger(3);
    // 用有序 Map 模拟 student 表，key 是学生 ID。
    private final Map<Integer, Student> students = new LinkedHashMap<>();

    /**
     * 初始化几条演示数据。
     */
    // Repository 创建时初始化内存中的示例数据。
    public StudentRepository() {
        // 插入第一条学生数据，方便 GET /api/students/1 演示。
        students.put(1, new Student(1, "Tom", 18, "Class A"));
        // 插入第二条学生数据，方便列表接口演示。
        students.put(2, new Student(2, "Lucy", 19, "Class B"));
    }

    /**
     * 查询所有学生。
     *
     * @return 学生列表
     */
    // 查询全部学生，模拟 SQL 中的 select * from student。
    public List<Student> findAll() {
        // 复制 Map 中的所有学生，避免外部直接操作内部集合。
        return new ArrayList<>(students.values());
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生，找不到返回 null
     */
    // 根据主键 ID 查询学生。
    public Student findById(Integer id) {
        // 从内存 Map 中读取学生；不存在时返回 null。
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
    // 保存新学生，模拟 insert 操作。
    public Student save(String name, Integer age, String className) {
        // 生成新 ID，并让计数器自增。
        Integer id = idGenerator.getAndIncrement();
        // 用新 ID 和请求参数创建学生对象。
        Student student = new Student(id, name, age, className);
        // 把新学生放入内存 Map，模拟写入数据库。
        students.put(id, student);
        // 返回保存后的学生，Controller 会把它放进响应 data。
        return student;
    }
}
