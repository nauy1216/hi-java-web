package com.example.minispringmvc.test.response;

import com.example.minispringmvc.annotation.ResponseBody;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.response.JsonReturnValueHandler;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import com.example.minispringmvc.test.fixture.MockHttpServletResponse;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * JsonReturnValueHandler 测试。
 *
 * <p>验证对象、集合、Map 等常见返回值能被写成 JSON。</p>
 */
class JsonReturnValueHandlerTest {
    private final JsonReturnValueHandler handler = new JsonReturnValueHandler();

    /**
     * 普通对象应该按字段序列化成 JSON。
     *
     * @throws Exception 反射或写响应失败时抛出
     */
    @Test
    void shouldWriteObjectAsJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handleReturnValue(new StudentView(1, "Tom", 18), handlerMethod("student"),
                MockHttpServletRequestFactory.get(Map.of()), response.servletResponse());

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertEquals("application/json;charset=UTF-8", response.getContentType());
        assertEquals("{\"id\":1,\"name\":\"Tom\",\"age\":18}", response.getBody());
    }

    /**
     * 集合和 Map 应该能被序列化。
     *
     * @throws Exception 反射或写响应失败时抛出
     */
    @Test
    void shouldWriteCollectionAndMapAsJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("names", List.of("Tom", "Lucy"));
        value.put("active", true);

        handler.handleReturnValue(value, handlerMethod("student"),
                MockHttpServletRequestFactory.get(Map.of()), response.servletResponse());

        assertEquals("{\"names\":[\"Tom\",\"Lucy\"],\"active\":true}", response.getBody());
    }

    /**
     * 获取测试 HandlerMethod。
     *
     * @param methodName 方法名
     * @return HandlerMethod
     * @throws NoSuchMethodException 方法不存在时抛出
     */
    private HandlerMethod handlerMethod(String methodName) throws NoSuchMethodException {
        SampleReturnController controller = new SampleReturnController();
        Method method = SampleReturnController.class.getDeclaredMethod(methodName);
        return new HandlerMethod(controller, SampleReturnController.class, method);
    }

    /**
     * 测试用 Controller。
     */
    private static final class SampleReturnController {
        /**
         * JSON 对象样本。
         *
         * @return 学生视图对象
         */
        @ResponseBody
        StudentView student() {
            return new StudentView(1, "Tom", 18);
        }
    }

    /**
     * JSON 测试对象。
     */
    private static final class StudentView {
        private final Integer id;
        private final String name;
        private final Integer age;

        /**
         * 创建学生视图。
         *
         * @param id ID
         * @param name 姓名
         * @param age 年龄
         */
        private StudentView(Integer id, String name, Integer age) {
            this.id = id;
            this.name = name;
            this.age = age;
        }
    }
}
