package com.example.minispringmvc.test.binding;

import com.example.minispringmvc.annotation.RequestBody;
import com.example.minispringmvc.binding.RequestBodyMethodArgumentResolver;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * RequestBodyMethodArgumentResolver 测试。
 *
 * <p>当前教学版只支持把请求体读取成字符串。</p>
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
    }
}
