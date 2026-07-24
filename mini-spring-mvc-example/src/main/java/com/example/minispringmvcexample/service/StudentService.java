package com.example.minispringmvcexample.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.minispring.annotation.Component;
import com.example.minispringmvcexample.model.Student;
import com.example.minispringmvcexample.model.StudentCreateRequest;
import com.example.minispringmvcexample.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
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
    private static final ObjectMapper objectMapper = new ObjectMapper();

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
     * 根据请求体创建学生。
     *
     * @param requestBody 原始请求体
     * @return 创建后的学生
     */
    public Student createStudent(String requestBody) {
        StudentCreateRequest request = parseCreateRequest(requestBody);
        log.info("Create student name={}, age={}, className={}",
                request.getName(), request.getAge(), request.getClassName());
        return studentRepository.save(request.getName(), request.getAge(), request.getClassName());
    }

    /**
     * 解析创建学生请求。
     *
     * <p>mini-spring-mvc 当前只负责把请求体作为原始字符串传进来；
     * 示例项目使用 Jackson 解析 JSON。这个设计故意贴近真实开源项目：
     * Web 框架负责请求分发，JSON 库负责 JSON 解析。</p>
     *
     * @param requestBody 原始请求体
     * @return 请求对象
     */
    private StudentCreateRequest parseCreateRequest(String requestBody) {
        try {
            StudentCreateRequest request = objectMapper.readValue(requestBody, StudentCreateRequest.class);
            validateCreateRequest(request);
            return request;
        } catch (IOException ex) {
            throw new IllegalArgumentException("Invalid JSON request body", ex);
        }
    }

    /**
     * 校验创建学生请求。
     *
     * @param request 请求对象
     */
    private void validateCreateRequest(StudentCreateRequest request) {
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
