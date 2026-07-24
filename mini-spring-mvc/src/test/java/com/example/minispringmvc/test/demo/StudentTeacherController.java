package com.example.minispringmvc.test.demo;

import com.example.minispringmvc.annotation.Controller;
import com.example.minispringmvc.annotation.GetMapping;
import com.example.minispringmvc.annotation.PathVariable;
import com.example.minispringmvc.annotation.PostMapping;
import com.example.minispringmvc.annotation.RequestBody;
import com.example.minispringmvc.annotation.RequestMapping;
import com.example.minispringmvc.annotation.RequestParam;
import com.example.minispringmvc.annotation.ResponseBody;

/**
 * Student / Teacher 示例接口 Controller。
 *
 * <p>这个类用于演示 REST 风格注解的使用方式，不依赖真实数据库。
 * 后续接 MySQL 时，只需要把 Repository 换成 JDBC 版本，Controller 写法不需要变化。</p>
 */
@Controller
@ResponseBody
@RequestMapping("/demo")
public class StudentTeacherController {
    private final StudentTeacherService service;

    /**
     * 构造器注入 Service。
     *
     * @param service 业务服务
     */
    public StudentTeacherController(StudentTeacherService service) {
        this.service = service;
    }

    /**
     * 查询学生列表，或者通过 query 参数查询单个学生。
     *
     * @param id 可选学生 ID
     * @return 学生列表文本
     */
    @GetMapping("/students")
    public String students(@RequestParam(value = "id", required = false) Integer id) {
        if (id != null) {
            return service.getStudent(id);
        }
        return service.listStudents();
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生文本
     */
    @GetMapping("/students/{id}")
    public String student(@PathVariable("id") Integer id) {
        return service.getStudent(id);
    }

    /**
     * 查询老师列表，或者通过 query 参数查询单个老师。
     *
     * @param id 可选老师 ID
     * @return 老师列表文本
     */
    @GetMapping("/teachers")
    public String teachers(@RequestParam(value = "id", required = false) Integer id) {
        if (id != null) {
            return service.getTeacher(id);
        }
        return service.listTeachers();
    }

    /**
     * 根据 ID 查询老师。
     *
     * @param id 老师 ID
     * @return 老师文本
     */
    @GetMapping("/teachers/{id}")
    public String teacher(@PathVariable("id") Integer id) {
        return service.getTeacher(id);
    }

    /**
     * 演示 POST + RequestBody。
     *
     * @param body 原始请求体
     * @return 响应文本
     */
    @PostMapping("/students")
    public String createStudent(@RequestBody String body) {
        return "received:" + body;
    }
}
