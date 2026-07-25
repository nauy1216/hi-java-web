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
@Component
public class StudentService {
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    /**
     * 构造器注入 Repository。
     *
     * <p>这种写法和真实 Spring 项目非常接近，也方便写测试。</p>
     *
     * @param studentRepository 学生数据访问对象
     */
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     * 查询学生列表。
     *
     * @return 学生列表
     */
    public List<Student> listStudents() {
        log.info("List students");
        return studentRepository.findAll();
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生
     */
    public Student getStudent(Integer id) {
        log.info("Get student by id={}", id);
        Student student = studentRepository.findById(id);
        if (student == null) {
            throw new IllegalArgumentException("Student not found: " + id);
        }
        return student;
    }

    /**
     * 根据请求对象创建学生。
     *
     * @param request 创建学生请求
     * @return 创建后的学生
     */
    public Student createStudent(StudentCreateRequest request) {
        validateCreateRequest(request);
        log.info("Create student name={}, age={}, className={}",
                request.getName(), request.getAge(), request.getClassName());
        return studentRepository.save(request.getName(), request.getAge(), request.getClassName());
    }

    /**
     * 校验创建学生请求。
     *
     * @param request 请求对象
     */
    private void validateCreateRequest(StudentCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (request.getAge() == null) {
            throw new IllegalArgumentException("age is required");
        }
        if (request.getClassName() == null || request.getClassName().isBlank()) {
            throw new IllegalArgumentException("className is required");
        }
    }
}
