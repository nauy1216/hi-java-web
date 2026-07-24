package com.example.minispringmvc.test.demo;

import com.example.minispring.annotation.Component;

import java.util.stream.Collectors;

/**
 * 学生和老师示例 Service。
 *
 * <p>Controller 不直接接触 Repository，而是通过 Service 获取业务结果。
 * 这样可以演示 mini-spring-mvc 和 mini-spring 的配合：Controller 由 MVC 调用，
 * Service / Repository 由 IoC 容器注入。</p>
 */
@Component
public class StudentTeacherService {
    private final StudentTeacherRepository repository;

    /**
     * 构造器注入 Repository。
     *
     * @param repository 数据访问对象
     */
    public StudentTeacherService(StudentTeacherRepository repository) {
        this.repository = repository;
    }

    /**
     * 查询学生列表。
     *
     * @return 响应文本
     */
    public String listStudents() {
        return repository.findStudents().stream()
                .map(Student::toResponseText)
                .collect(Collectors.joining(";"));
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 响应文本
     */
    public String getStudent(Integer id) {
        return repository.findStudentById(id).toResponseText();
    }

    /**
     * 查询老师列表。
     *
     * @return 响应文本
     */
    public String listTeachers() {
        return repository.findTeachers().stream()
                .map(Teacher::toResponseText)
                .collect(Collectors.joining(";"));
    }

    /**
     * 根据 ID 查询老师。
     *
     * @param id 老师 ID
     * @return 响应文本
     */
    public String getTeacher(Integer id) {
        return repository.findTeacherById(id).toResponseText();
    }
}
