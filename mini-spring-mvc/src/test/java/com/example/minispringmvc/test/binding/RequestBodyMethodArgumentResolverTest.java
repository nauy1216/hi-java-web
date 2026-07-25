package com.example.minispringmvc.test.binding;

import com.example.minispringmvc.annotation.RequestBody;
import com.example.minispringmvc.binding.RequestBodyMethodArgumentResolver;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * RequestBodyMethodArgumentResolver 测试。
 *
 * <p>覆盖原始字符串读取和 JSON 到 Java 对象的自动绑定。</p>
 */
class RequestBodyMethodArgumentResolverTest {
    /**
     * 应该能读取原始请求体文本。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldReadRawRequestBody() throws NoSuchMethodException {
        Method method = SampleParameters.class.getDeclaredMethod("withBody", String.class);
        Parameter parameter = method.getParameters()[0];

        Object value = new RequestBodyMethodArgumentResolver().resolveArgument(parameter, null,
                MockHttpServletRequestFactory.post(Map.of(), "{\"name\":\"Tom\"}"), null);

        assertEquals("{\"name\":\"Tom\"}", value);
    }

    /**
     * 应该能把 JSON 请求体自动绑定成 Java 对象。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldBindJsonRequestBodyToObject() throws NoSuchMethodException {
        Method method = SampleParameters.class.getDeclaredMethod("withUser", UserCreateRequest.class);
        Parameter parameter = method.getParameters()[0];

        Object value = new RequestBodyMethodArgumentResolver().resolveArgument(parameter, null,
                MockHttpServletRequestFactory.post(Map.of(), "{\"name\":\"Tom\",\"age\":18}"), null);

        assertInstanceOf(UserCreateRequest.class, value);
        UserCreateRequest request = (UserCreateRequest) value;
        assertEquals("Tom", request.name);
        assertEquals(18, request.age);
    }

    /**
     * 提供反射参数样本。
     */
    private static final class SampleParameters {
        /**
         * 请求体参数样本。
         *
         * @param body 原始请求体
         */
        void withBody(@RequestBody String body) {
        }

        /**
         * Java 对象请求体参数样本。
         *
         * @param request 创建用户请求
         */
        void withUser(@RequestBody UserCreateRequest request) {
        }
    }

    /**
     * 测试用请求对象。
     */
    private static final class UserCreateRequest {
        private String name;
        private Integer age;
    }
}
