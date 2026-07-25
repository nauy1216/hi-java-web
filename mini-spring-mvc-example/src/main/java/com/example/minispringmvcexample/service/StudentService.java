package com.example.minispringmvcexample.service;

import com.example.minispring.annotation.Component;
import com.example.minispringmvcexample.model.Student;
import com.example.minispringmvcexample.model.StudentCreateRequest;
import com.example.minispringmvcexample.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 学生业务服务。
 *
 * <p>Service 层负责业务规则，例如参数校验、找不到数据时抛业务异常等。
 * Controller 只负责接收请求和返回响应，避免业务逻辑堆在 Web 层。</p>
 */
// 把 Service 注册成 mini-spring Bean，Controller 构造器才能注入它。
@Component
// 学生业务服务，负责业务规则和数据访问编排。
public class StudentService {
    // 创建当前类专用日志对象，用于记录业务操作。
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    // Service 依赖 Repository 完成学生数据读写。
    private final StudentRepository studentRepository;

    /**
     * 构造器注入 Repository。
     *
     * <p>这种写法和真实 Spring 项目非常接近，也方便写测试。</p>
     *
     * @param studentRepository 学生数据访问对象
     */
    // 构造器参数由 mini-spring 自动注入 Repository Bean。
    public StudentService(StudentRepository studentRepository) {
        // 保存 Repository 引用，供业务方法使用。
        this.studentRepository = studentRepository;
    }

    /**
     * 查询学生列表。
     *
     * @return 学生列表
     */
    // 处理查询学生列表的业务。
    public List<Student> listStudents() {
        // 记录一次列表查询操作，方便观察接口调用。
        log.info("List students");
        // 委托 Repository 查询所有学生。
        return studentRepository.findAll();
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生
     */
    // 处理按 ID 查询学生的业务。
    public Student getStudent(Integer id) {
        // 记录查询的学生 ID。
        log.info("Get student by id={}", id);
        // 从 Repository 查询学生。
        Student student = studentRepository.findById(id);
        // 如果 Repository 返回 null，说明没有对应学生。
        if (student == null) {
            // 抛业务异常，Controller 的 @ExceptionHandler 会处理。
            throw new IllegalArgumentException("Student not found: " + id);
        }
        // 查询成功时返回学生对象。
        return student;
    }

    /**
     * 根据请求对象创建学生。
     *
     * @param request 创建学生请求
     * @return 创建后的学生
     */
    // 处理创建学生的业务。
    public Student createStudent(StudentCreateRequest request) {
        // 创建前先校验请求体，防止保存非法数据。
        validateCreateRequest(request);
        // 记录创建请求中的核心字段。
        log.info("Create student name={}, age={}, className={}",
                request.getName(), request.getAge(), request.getClassName());
        // 委托 Repository 保存并返回新学生。
        return studentRepository.save(request.getName(), request.getAge(), request.getClassName());
    }

    /**
     * 校验创建学生请求。
     *
     * @param request 请求对象
     */
    // 校验创建学生请求是否满足业务要求。
    private void validateCreateRequest(StudentCreateRequest request) {
        // 如果请求体为空或绑定失败后没有对象，就不能继续创建。
        if (request == null) {
            // 抛出业务异常，提示调用方必须传请求体。
            throw new IllegalArgumentException("request body is required");
        }
        // 姓名不能为空，也不能是空白字符串。
        if (request.getName() == null || request.getName().isBlank()) {
            // 抛出业务异常，提示 name 必填。
            throw new IllegalArgumentException("name is required");
        }
        // 年龄必须传入，当前先不做范围校验。
        if (request.getAge() == null) {
            // 抛出业务异常，提示 age 必填。
            throw new IllegalArgumentException("age is required");
        }
        // 班级不能为空，也不能是空白字符串。
        if (request.getClassName() == null || request.getClassName().isBlank()) {
            // 抛出业务异常，提示 className 必填。
            throw new IllegalArgumentException("className is required");
        }
    }
}
