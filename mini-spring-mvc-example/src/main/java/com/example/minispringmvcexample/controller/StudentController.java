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
// 把当前类交给 mini-spring-mvc 管理，作为处理 HTTP 请求的控制器。
@Controller
// 当前类中接口方法返回的对象会直接写入响应体，并由 Jackson 转成 JSON。
@ResponseBody
// 给当前 Controller 中所有接口统一加上 /api/students 路径前缀。
@RequestMapping("/api/students")
// 学生资源 Controller，对外暴露学生相关 RESTful API。
public class StudentController {
    // Controller 不直接访问数据层，而是通过 Service 调用业务逻辑。
    private final StudentService studentService;

    /**
     * 构造器注入 Service。
     *
     * @param studentService 学生业务服务
     */
    // 构造器参数由 mini-spring 自动注入 StudentService Bean。
    public StudentController(StudentService studentService) {
        // 保存注入进来的 Service，后续每个接口方法都通过它完成业务处理。
        this.studentService = studentService;
    }

    /**
     * 查询学生列表。
     *
     * <p>接口：GET /api/students</p>
     *
     * @return 统一响应，data 为学生列表
     */
    // 没写具体路径，表示 GET /api/students 会进入这个方法。
    @GetMapping
    // 查询学生列表，并用统一响应对象包起来。
    public ApiResponse<List<Student>> listStudents() {
        // 调用 Service 获取列表，再构造成 success=true 的响应。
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
    // 把 GET /api/students/1 这种路径映射到当前方法。
    @GetMapping("/{id}")
    // 从路径变量 {id} 中取值，并转换成 Integer。
    public ApiResponse<Student> getStudent(@PathVariable("id") Integer id) {
        // 调用 Service 查询单个学生，找不到时 Service 会抛业务异常。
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
    // 没写具体路径，表示 POST /api/students 会进入这个方法。
    @PostMapping
    // 请求体 JSON 会被 mini-spring-mvc 用 Jackson 绑定成请求对象。
    public ApiResponse<Student> createStudent(@RequestBody StudentCreateRequest request) {
        // 调用 Service 创建学生，并把创建结果作为响应 data。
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
    // 当前 Controller 中抛出 IllegalArgumentException 时，交给该方法处理。
    @ExceptionHandler(IllegalArgumentException.class)
    // 接收业务异常对象，读取其中的错误信息。
    public ApiResponse<Object> handleIllegalArgument(IllegalArgumentException exception) {
        // 把异常消息包装成统一失败响应，避免把堆栈直接暴露给调用方。
        return ApiResponse.error(exception.getMessage());
    }
}
