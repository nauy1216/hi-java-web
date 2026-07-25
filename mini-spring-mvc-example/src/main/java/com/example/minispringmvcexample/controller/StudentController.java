package com.example.minispringmvcexample.controller;

import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.ExceptionHandler;
import com.example.minispringmvc.annotation.GetMapping;
import com.example.minispringmvc.annotation.PathVariable;
import com.example.minispringmvc.annotation.PostMapping;
import com.example.minispringmvc.annotation.RequestBody;
import com.example.minispringmvc.annotation.ResponseBody;
import com.example.minispringmvc.annotation.RequestMapping;
import com.example.minispringmvcexample.model.ApiResponse;
import com.example.minispringmvcexample.model.Student;
import com.example.minispringmvcexample.model.StudentCreateRequest;
import com.example.minispringmvcexample.service.StudentService;

import java.util.List;

/**
 * 学生 RESTful API Controller。
 *
 * <p>写法刻意贴近标准 Spring MVC：</p>
 *
 * <ul>
 *   <li>{@code @Controller}：声明 Web 控制器</li>
 *   <li>{@code @ResponseBody}：返回对象直接写入响应体</li>
 *   <li>{@code @RequestMapping("/api/students")}：声明资源路径前缀</li>
 *   <li>{@code @GetMapping} / {@code @PostMapping}：声明具体接口</li>
 * </ul>
 */
@Controller
@ResponseBody
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    /**
     * 构造器注入 Service。
     *
     * @param studentService 学生业务服务
     */
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /**
     * 查询学生列表。
     *
     * <p>接口：GET /api/students</p>
     *
     * @return 统一响应，data 为学生列表
     */
    @GetMapping
    public ApiResponse<List<Student>> listStudents() {
        return ApiResponse.ok(studentService.listStudents());
    }

    /**
     * 根据 ID 查询学生。
     *
     * <p>接口：GET /api/students/{id}</p>
     *
     * @param id 路径变量中的学生 ID
     * @return 统一响应，data 为学生对象
     */
    @GetMapping("/{id}")
    public ApiResponse<Student> getStudent(@PathVariable("id") Integer id) {
        return ApiResponse.ok(studentService.getStudent(id));
    }

    /**
     * 创建学生。
     *
     * <p>接口：POST /api/students</p>
     *
     * <p>当前 mini-spring-mvc 已支持使用 Jackson 把 JSON 请求体自动绑定成 Java 对象。</p>
     *
     * @param request 创建学生请求
     * @return 统一响应，data 为新建学生
     */
    @PostMapping
    public ApiResponse<Student> createStudent(@RequestBody StudentCreateRequest request) {
        return ApiResponse.ok(studentService.createStudent(request));
    }

    /**
     * 处理当前 Controller 中的业务异常。
     *
     * <p>真实 Spring MVC 中也可以在 Controller 内写 {@code @ExceptionHandler}，
     * 或者使用 {@code @ControllerAdvice} 做全局异常处理。当前 mini-spring-mvc 先支持局部处理。</p>
     *
     * @param exception 业务异常
     * @return 统一失败响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<Object> handleIllegalArgument(IllegalArgumentException exception) {
        return ApiResponse.error(exception.getMessage());
    }
}
