package com.example.minispringmvc.test.response;

import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.response.ReturnValueHandlerComposite;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import com.example.minispringmvc.test.fixture.MockHttpServletResponse;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * ReturnValueHandlerComposite 测试。
 *
 * <p>组合对象负责处理 null 返回值，以及把非 null 返回值分发给具体处理器。</p>
 */
class ReturnValueHandlerCompositeTest {
    /**
     * Controller 返回 null 时应该返回 204。
     *
     * @throws Exception 测试反射或写响应失败时抛出
     */
    @Test
    void shouldWriteNoContentForNullReturnValue() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        ReturnValueHandlerComposite.defaultHandlers().handleReturnValue(null, handlerMethod("nullBody"),
                MockHttpServletRequestFactory.get(Map.of()), response.servletResponse());

        assertEquals(HttpServletResponse.SC_NO_CONTENT, response.getStatus());
        assertEquals("", response.getBody());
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
         * null 返回值样本。
         *
         * @return null
         */
        Object nullBody() throws IOException {
            return null;
        }
    }
}
