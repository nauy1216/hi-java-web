package com.example.minispringmvcexample.test;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispring.context.env.ConversionService;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.handler.HandlerAdapter;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.handler.SimpleHandlerMapping;
import com.example.minispringmvcexample.config.WebAppConfig;
import com.example.minispringmvcexample.model.ApiResponse;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.StringReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * StudentController 示例测试。
 *
 * <p>这里不启动真实 Tomcat，而是直接使用 HandlerMapping 和 HandlerAdapter 模拟 MVC 调用链。
 * 目的是确认示例项目能被 mini-spring 和 mini-spring-mvc 正确扫描、注入和调用。</p>
 */
class StudentControllerTest {
    /**
     * GET /api/students 应该返回统一响应对象。
     */
    @Test
    void shouldListStudents() {
        Object returnValue = invoke(RequestMethod.GET, "/api/students", "");

        assertInstanceOf(ApiResponse.class, returnValue);
    }

    /**
     * GET /api/students/1 应该通过路径变量查询学生。
     */
    @Test
    void shouldGetStudentById() {
        Object returnValue = invoke(RequestMethod.GET, "/api/students/1", "");

        assertInstanceOf(ApiResponse.class, returnValue);
    }

    /**
     * POST /api/students 应该读取原始请求体并创建学生。
     */
    @Test
    void shouldCreateStudent() {
        Object returnValue = invoke(RequestMethod.POST, "/api/students",
                "{\"name\":\"Jack\",\"age\":20,\"className\":\"Class C\"}");

        assertNotNull(returnValue);
        assertInstanceOf(ApiResponse.class, returnValue);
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
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(WebAppConfig.class)) {
            SimpleHandlerMapping handlerMapping = new SimpleHandlerMapping(context,
                    "com.example.minispringmvcexample");
            HandlerMethod handlerMethod = handlerMapping.getHandler(requestMethod, path);
            HandlerAdapter handlerAdapter = new HandlerAdapter(context.getBean(ConversionService.class));
            return handlerAdapter.handle(handlerMethod, request(requestMethod.name(), body), null);
        }
    }

    /**
     * 创建测试用 request。
     *
     * @param method HTTP 方法
     * @param body 请求体
     * @return request 代理对象
     */
    private HttpServletRequest request(String method, String body) {
        InvocationHandler handler = new RequestInvocationHandler(method, body);
        return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, handler);
    }

    /**
     * 极简 request 调用处理器。
     */
    private static final class RequestInvocationHandler implements InvocationHandler {
        private final String httpMethod;
        private final String body;

        /**
         * 创建调用处理器。
         *
         * @param httpMethod HTTP 方法
         * @param body 请求体
         */
        private RequestInvocationHandler(String httpMethod, String body) {
            this.httpMethod = httpMethod;
            this.body = body;
        }

        /**
         * 处理 request 方法调用。
         *
         * @param proxy 代理对象
         * @param method 被调用的方法
         * @param args 参数
         * @return 方法返回值
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if ("getMethod".equals(method.getName())) {
                return httpMethod;
            }
            if ("getReader".equals(method.getName())) {
                return new BufferedReader(new StringReader(body));
            }
            if ("getParameter".equals(method.getName())) {
                return Map.of().get(args[0]);
            }
            return defaultValue(method.getReturnType());
        }

        /**
         * 返回未实现方法默认值。
         *
         * @param returnType 返回类型
         * @return 默认值
         */
        private Object defaultValue(Class<?> returnType) {
            if (!returnType.isPrimitive()) {
                return null;
            }
            if (returnType == boolean.class) {
                return false;
            }
            if (returnType == int.class) {
                return 0;
            }
            if (returnType == long.class) {
                return 0L;
            }
            return null;
        }
    }
}
