package com.example.minispringmvc.test.binding;

import com.example.minispringmvc.binding.ServletRequestResponseMethodArgumentResolver;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ServletRequestResponseMethodArgumentResolver 测试。
 *
 * <p>专门验证 Controller 方法参数中声明 request / response 时，框架能直接注入当前对象。</p>
 */
class ServletRequestResponseMethodArgumentResolverTest {
    private final ServletRequestResponseMethodArgumentResolver resolver =
            new ServletRequestResponseMethodArgumentResolver();

    /**
     * 应该支持 HttpServletRequest 类型参数。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldSupportRequestParameter() throws NoSuchMethodException {
        Parameter parameter = parameter("withRequest", 0);

        assertTrue(resolver.supportsParameter(parameter));
    }

    /**
     * 应该把当前 request 对象直接返回。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldResolveRequestParameter() throws NoSuchMethodException {
        Parameter parameter = parameter("withRequest", 0);
        HttpServletRequest request = org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
                com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory.get(java.util.Map.of()));

        Object value = resolver.resolveArgument(parameter, null, request, null);

        assertSame(request, value);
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
        for (Method candidate : SampleParameters.class.getDeclaredMethods()) {
            if (candidate.getName().equals(methodName)) {
                return candidate.getParameters()[index];
            }
        }
        throw new NoSuchMethodException(methodName);
    }

    /**
     * 提供反射参数样本。
     */
    private static final class SampleParameters {
        /**
         * request 参数样本。
         *
         * @param request HTTP 请求
         */
        void withRequest(HttpServletRequest request) {
        }

        /**
         * response 参数样本。
         *
         * @param response HTTP 响应
         */
        void withResponse(HttpServletResponse response) {
        }
    }
}
