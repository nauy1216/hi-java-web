package com.example.minispringmvc.test.binding;

import com.example.minispringmvc.annotation.RequestParam;
import com.example.minispringmvc.binding.RequestParamMethodArgumentResolver;
import com.example.minispringmvc.exception.BadRequestException;
import com.example.minispring.context.env.DefaultConversionService;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * RequestParamMethodArgumentResolver 测试。
 *
 * <p>这个测试类专门覆盖请求参数读取、默认值、必填校验和类型转换。</p>
 */
class RequestParamMethodArgumentResolverTest {
    private final RequestParamMethodArgumentResolver resolver =
            new RequestParamMethodArgumentResolver(new DefaultConversionService());

    /**
     * 应该能把字符串请求参数转换成目标类型。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldResolveAndConvertRequestParam() throws NoSuchMethodException {
        Object value = resolver.resolveArgument(parameter("withInteger", 0),
                null, MockHttpServletRequestFactory.get(Map.of("age", "18")), null);

        assertEquals(18, value);
    }

    /**
     * 参数缺失但设置了默认值时，应该使用默认值。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldUseDefaultValue() throws NoSuchMethodException {
        Object value = resolver.resolveArgument(parameter("withDefaultValue", 0),
                null, MockHttpServletRequestFactory.get(Map.of()), null);

        assertEquals(1, value);
    }

    /**
     * 非必填参数缺失时，应该返回 null。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldReturnNullForOptionalMissingParam() throws NoSuchMethodException {
        Object value = resolver.resolveArgument(parameter("withOptional", 0),
                null, MockHttpServletRequestFactory.get(Map.of()), null);

        assertNull(value);
    }

    /**
     * 必填参数缺失时，应该抛出 BadRequestException。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldRejectMissingRequiredParam() throws NoSuchMethodException {
        assertThrows(BadRequestException.class, () -> resolver.resolveArgument(parameter("withInteger", 0),
                null, MockHttpServletRequestFactory.get(Map.of()), null));
    }

    /**
     * 获取测试方法参数。
     *
     * @param methodName 方法名
     * @param index 参数下标
     * @return 方法参数
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    private Parameter parameter(String methodName, int index) throws NoSuchMethodException {
        Method method = SampleParameters.class.getDeclaredMethods()[0];
        for (Method candidate : SampleParameters.class.getDeclaredMethods()) {
            if (candidate.getName().equals(methodName)) {
                method = candidate;
                break;
            }
        }
        return method.getParameters()[index];
    }

    /**
     * 提供反射参数样本。
     */
    private static final class SampleParameters {
        /**
         * 整数参数样本。
         *
         * @param age 年龄
         */
        void withInteger(@RequestParam("age") Integer age) {
        }

        /**
         * 默认值参数样本。
         *
         * @param page 页码
         */
        void withDefaultValue(@RequestParam(value = "page", defaultValue = "1") int page) {
        }

        /**
         * 可选参数样本。
         *
         * @param keyword 关键字
         */
        void withOptional(@RequestParam(value = "keyword", required = false) String keyword) {
        }
    }
}
