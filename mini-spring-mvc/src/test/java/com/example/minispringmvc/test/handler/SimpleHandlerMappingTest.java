package com.example.minispringmvc.test.handler;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.exception.HttpRequestMethodNotSupportedException;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.handler.SimpleHandlerMapping;
import com.example.minispringmvc.test.fixture.MvcTestConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * SimpleHandlerMapping 测试。
 *
 * <p>这个测试类专门覆盖“扫描 Controller 并建立 URL 映射”的能力。
 * 后续如果支持路径变量、重复映射检测、类级别路径合并等场景，都可以继续放在这里。</p>
 */
class SimpleHandlerMappingTest {
    /**
     * GET 请求应该能找到 Controller 方法。
     */
    @Test
    void shouldMapGetHandler() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MvcTestConfig.class)) {
            SimpleHandlerMapping handlerMapping = new SimpleHandlerMapping(context, "com.example.minispringmvc.test");

            HandlerMethod handlerMethod = handlerMapping.getHandler(RequestMethod.GET, "/api/hello");

            assertTrue(handlerMethod.isResponseBody());
        }
    }

    /**
     * POST 请求应该能找到只声明 POST 的 Controller 方法。
     */
    @Test
    void shouldMapPostHandler() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MvcTestConfig.class)) {
            SimpleHandlerMapping handlerMapping = new SimpleHandlerMapping(context, "com.example.minispringmvc.test");

            HandlerMethod handlerMethod = handlerMapping.getHandler(RequestMethod.POST, "/api/create");

            assertTrue(handlerMethod.isResponseBody());
        }
    }

    /**
     * 路径存在但请求方法不匹配时，应该抛出 405 对应的异常。
     */
    @Test
    void shouldDetectMethodMismatch() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MvcTestConfig.class)) {
            SimpleHandlerMapping handlerMapping = new SimpleHandlerMapping(context, "com.example.minispringmvc.test");

            assertThrows(HttpRequestMethodNotSupportedException.class,
                    () -> handlerMapping.getHandler(RequestMethod.GET, "/api/create"));
        }
    }
}
