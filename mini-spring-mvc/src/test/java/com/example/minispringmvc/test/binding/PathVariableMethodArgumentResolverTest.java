package com.example.minispringmvc.test.binding;

import com.example.minispring.context.env.DefaultConversionService;
import com.example.minispringmvc.annotation.PathVariable;
import com.example.minispringmvc.binding.PathVariableMethodArgumentResolver;
import com.example.minispringmvc.handler.HandlerMethod;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * PathVariableMethodArgumentResolver 测试。
 *
 * <p>专门验证 URL 模板中的路径变量能被读取，并通过 ConversionService 转换成目标类型。</p>
 */
class PathVariableMethodArgumentResolverTest {
    /**
     * 应该能解析并转换路径变量。
     *
     * @throws NoSuchMethodException 反射方法不存在时抛出
     */
    @Test
    void shouldResolvePathVariable() throws NoSuchMethodException {
        Method method = SampleParameters.class.getDeclaredMethod("withId", Integer.class);
        Parameter parameter = method.getParameters()[0];
        HandlerMethod handlerMethod = new HandlerMethod(new SampleParameters(), SampleParameters.class,
                method, Map.of("id", "7"));

        Object value = new PathVariableMethodArgumentResolver(new DefaultConversionService())
                .resolveArgument(parameter, handlerMethod, null, null);

        assertEquals(7, value);
    }

    /**
     * 提供反射参数样本。
     */
    private static final class SampleParameters {
        /**
         * 路径变量参数样本。
         *
         * @param id 主键 ID
         */
        void withId(@PathVariable("id") Integer id) {
        }
    }
}
