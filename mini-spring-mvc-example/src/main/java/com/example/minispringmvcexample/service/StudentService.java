package com.example.minispringmvcexample.service;

import com.example.minispring.annotation.Component;
import com.example.minispringmvcexample.model.Student;
import com.example.minispringmvcexample.model.StudentCreateRequest;
import com.example.minispringmvcexample.repository.StudentRepository;

import java.util.List;

/**
 * 学生业务服务。
 *
 * <p>Service 层负责业务规则，例如参数校验、找不到数据时抛业务异常等。
 * Controller 只负责接收请求和返回响应，避免业务逻辑堆在 Web 层。</p>
 */
@Component
public class StudentService {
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
        return studentRepository.findAll();
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生
     */
    public Student getStudent(Integer id) {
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
        return studentRepository.save(request.getName(), request.getAge(), request.getClassName());
    }

    /**
     * 解析创建学生请求。
     *
     * <p>为了不引入 JSON 库，这里使用一种非常简单的教学格式：
     * {@code name=Jack&age=20&className=Class C}。
     * 后续 mini-spring-mvc 支持对象绑定后，可以改成真正的 JSON 请求体。</p>
     *
     * @param requestBody 原始请求体
     * @return 请求对象
     */
    private StudentCreateRequest parseCreateRequest(String requestBody) {
        String name = null;
        Integer age = null;
        String className = null;

        String[] pairs = requestBody == null ? new String[0] : requestBody.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            if (parts.length != 2) {
                continue;
            }
            if ("name".equals(parts[0])) {
                name = parts[1];
            } else if ("age".equals(parts[0])) {
                age = Integer.valueOf(parts[1]);
            } else if ("className".equals(parts[0])) {
                className = parts[1];
            }
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (age == null) {
            throw new IllegalArgumentException("age is required");
        }
        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException("className is required");
        }
        return new StudentCreateRequest(name, age, className);
    }
}
