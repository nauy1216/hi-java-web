package com.example.minispringmvc.test.servlet;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import com.example.minispringmvc.test.fixture.MockHttpServletResponse;
import com.example.minispringmvc.test.fixture.MvcTestConfig;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * DispatcherServlet 测试。
 *
 * <p>这里直接覆盖 Servlet 总入口的状态码和统一错误响应，避免只测试底层组件导致主流程遗漏。</p>
 */
class DispatcherServletTest {
    /**
     * 正常请求应该返回 Controller 响应。
     *
     * @throws IOException 写响应失败时抛出
     */
    @Test
    void shouldDispatchRequest() throws IOException {
        MockHttpServletResponse response = service("GET", "/api/hello", Map.of());

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertEquals("hello mini mvc", response.getBody());
    }

    /**
     * 找不到路径时应该返回 404 JSON。
     *
     * @throws IOException 写响应失败时抛出
     */
    @Test
    void shouldReturn404ForMissingHandler() throws IOException {
        MockHttpServletResponse response = service("GET", "/missing", Map.of());

        assertEquals(HttpServletResponse.SC_NOT_FOUND, response.getStatus());
        assertEquals("application/json;charset=UTF-8", response.getContentType());
        assertEquals("{\"status\":404,\"message\":\"No handler found for GET /missing\"}", response.getBody());
    }

    /**
     * 路径存在但请求方法不匹配时应该返回 405 JSON。
     *
     * @throws IOException 写响应失败时抛出
     */
    @Test
    void shouldReturn405ForMethodMismatch() throws IOException {
        MockHttpServletResponse response = service("GET", "/api/create", Map.of());

        assertEquals(HttpServletResponse.SC_METHOD_NOT_ALLOWED, response.getStatus());
        assertEquals("{\"status\":405,\"message\":\"Request method GET is not supported for /api/create\"}",
                response.getBody());
    }

    /**
     * 必填参数缺失时应该返回 400 JSON。
     *
     * @throws IOException 写响应失败时抛出
     */
    @Test
    void shouldReturn400ForBadRequest() throws IOException {
        MockHttpServletResponse response = service("GET", "/api/student", Map.of("name", "Tom"));

        assertEquals(HttpServletResponse.SC_BAD_REQUEST, response.getStatus());
        assertEquals("{\"status\":400,\"message\":\"Missing required request parameter: age\"}",
                response.getBody());
    }

    /**
     * Controller 未被 @ExceptionHandler 处理的异常应该返回 500 JSON。
     *
     * @throws IOException 写响应失败时抛出
     */
    @Test
    void shouldReturn500ForUnhandledControllerException() throws IOException {
        MockHttpServletResponse response = service("GET", "/api/boom", Map.of());

        assertEquals(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, response.getStatus());
        assertEquals("{\"status\":500,\"message\":\"boom\"}", response.getBody());
    }

    /**
     * Controller 中的 @ExceptionHandler 应该能处理匹配异常。
     *
     * @throws IOException 写响应失败时抛出
     */
    @Test
    void shouldUseControllerExceptionHandler() throws IOException {
        MockHttpServletResponse response = service("GET", "/api/handled-error", Map.of());

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertEquals("handled:bad argument", response.getBody());
    }

    /**
     * 执行一次 DispatcherServlet 请求。
     *
     * @param httpMethod HTTP 方法
     * @param requestUri 请求 URI
     * @param parameters 请求参数
     * @return 测试响应
     * @throws IOException 写响应失败时抛出
     */
    private MockHttpServletResponse service(String httpMethod,
                                            String requestUri,
                                            Map<String, String> parameters) throws IOException {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MvcTestConfig.class)) {
            TestDispatcherServlet servlet = new TestDispatcherServlet();
            servlet.initForTest(context, "com.example.minispringmvc.test");
            MockHttpServletResponse response = new MockHttpServletResponse();
            servlet.doService(MockHttpServletRequestFactory.request(httpMethod, requestUri, parameters),
                    response.servletResponse());
            return response;
        }
    }
}
