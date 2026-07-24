package com.example.minispringmvc.test.demo;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.handler.HandlerAdapter;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.handler.SimpleHandlerMapping;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import com.example.minispringmvc.test.fixture.MvcTestConfig;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Student / Teacher 示例接口测试。
 *
 * <p>这里覆盖 TODO 中的学生和老师单表查询示例，同时演示 REST 风格注解：
 * {@code @GetMapping}、{@code @PostMapping}、{@code @PathVariable}、{@code @RequestBody}。</p>
 */
class StudentTeacherControllerTest {
    /**
     * GET /demo/students 应该返回学生列表。
     */
    @Test
    void shouldListStudents() {
        Object returnValue = invoke(RequestMethod.GET, "/demo/students", "");

        assertEquals("1,Tom,18,Class A;2,Lucy,19,Class B", returnValue);
    }

    /**
     * GET /demo/students/1 应该根据路径变量查询学生。
     */
    @Test
    void shouldGetStudentByPathVariable() {
        Object returnValue = invoke(RequestMethod.GET, "/demo/students/1", "");

        assertEquals("1,Tom,18,Class A", returnValue);
    }

    /**
     * GET /demo/students?id=2 应该根据 query 参数查询学生。
     */
    @Test
    void shouldGetStudentByRequestParam() {
        Object returnValue = invoke(RequestMethod.GET, "/demo/students", Map.of("id", "2"), "");

        assertEquals("2,Lucy,19,Class B", returnValue);
    }

    /**
     * GET /demo/teachers 应该返回老师列表。
     */
    @Test
    void shouldListTeachers() {
        Object returnValue = invoke(RequestMethod.GET, "/demo/teachers", "");

        assertEquals("1,Alice,Math,Professor;2,Bob,English,Lecturer", returnValue);
    }

    /**
     * GET /demo/teachers/2 应该根据路径变量查询老师。
     */
    @Test
    void shouldGetTeacherByPathVariable() {
        Object returnValue = invoke(RequestMethod.GET, "/demo/teachers/2", "");

        assertEquals("2,Bob,English,Lecturer", returnValue);
    }

    /**
     * GET /demo/teachers?id=1 应该根据 query 参数查询老师。
     */
    @Test
    void shouldGetTeacherByRequestParam() {
        Object returnValue = invoke(RequestMethod.GET, "/demo/teachers", Map.of("id", "1"), "");

        assertEquals("1,Alice,Math,Professor", returnValue);
    }

    /**
     * POST /demo/students 应该读取原始请求体。
     */
    @Test
    void shouldReadRequestBodyForPostMapping() {
        Object returnValue = invoke(RequestMethod.POST, "/demo/students", "{\"name\":\"Jack\"}");

        assertEquals("received:{\"name\":\"Jack\"}", returnValue);
    }

    /**
     * 执行一次模拟请求。
     *
     * @param requestMethod 请求方法
     * @param path 请求路径
     * @param body 请求体
     * @return Controller 返回值
     */
    private Object invoke(RequestMethod requestMethod, String path, String body) {
        return invoke(requestMethod, path, Map.of(), body);
    }

    /**
     * 执行一次带请求参数的模拟请求。
     *
     * @param requestMethod 请求方法
     * @param path 请求路径
     * @param parameters 请求参数
     * @param body 请求体
     * @return Controller 返回值
     */
    private Object invoke(RequestMethod requestMethod, String path, Map<String, String> parameters, String body) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MvcTestConfig.class)) {
            SimpleHandlerMapping handlerMapping = new SimpleHandlerMapping(context, "com.example.minispringmvc.test");
            HandlerMethod handlerMethod = handlerMapping.getHandler(requestMethod, path);
            HandlerAdapter handlerAdapter = new HandlerAdapter(
                    context.getBean(com.example.minispring.context.env.ConversionService.class));
            if (requestMethod == RequestMethod.POST) {
                return handlerAdapter.handle(handlerMethod, MockHttpServletRequestFactory.post(parameters, body), null);
            }
            return handlerAdapter.handle(handlerMethod, MockHttpServletRequestFactory.get(parameters), null);
        }
    }
}
