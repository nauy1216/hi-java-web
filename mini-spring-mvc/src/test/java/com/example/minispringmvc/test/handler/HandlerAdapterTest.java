package com.example.minispringmvc.test.handler;

import com.example.minispring.context.AnnotationConfigApplicationContext;
import com.example.minispringmvc.annotation.RequestMethod;
import com.example.minispringmvc.handler.HandlerAdapter;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.handler.SimpleHandlerMapping;
import com.example.minispringmvc.test.fixture.MvcTestConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * HandlerAdapter 测试。
 *
 * <p>HandlerAdapter 的核心职责是调用 HandlerMapping 找到的 Controller 方法。
 * 当前最小 MVC 闭环只支持无参数方法，所以这里先验证最基础的方法调用链路。</p>
 */
class HandlerAdapterTest {
    /**
     * 应该能调用无参数 Controller 方法并拿到返回值。
     */
    @Test
    void shouldInvokeNoArgumentHandlerMethod() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MvcTestConfig.class)) {
            SimpleHandlerMapping handlerMapping = new SimpleHandlerMapping(context, "com.example.minispringmvc.test");
            HandlerMethod handlerMethod = handlerMapping.getHandler(RequestMethod.GET, "/api/hello");

            Object returnValue = new HandlerAdapter().handle(handlerMethod, null, null);

            assertEquals("hello mini mvc", returnValue);
        }
    }
}
