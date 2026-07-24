package com.example.minispringmvc.test.response;

import com.example.minispringmvc.annotation.ResponseBody;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.response.StringReturnValueHandler;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import com.example.minispringmvc.test.fixture.MockHttpServletResponse;
import com.example.minispringmvc.view.ModelAndView;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * StringReturnValueHandler 测试。
 *
 * <p>字符串返回值既可能是响应体，也可能是视图名，所以需要分场景测试。</p>
 */
class StringReturnValueHandlerTest {
    private final StringReturnValueHandler handler = new StringReturnValueHandler();

    /**
     * 标注 @ResponseBody 的 String 应该直接写入响应体。
     *
     * @throws Exception 反射或写响应失败时抛出
     */
    @Test
    void shouldWriteResponseBodyText() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handleReturnValue("hello", handlerMethod("textBody"),
                MockHttpServletRequestFactory.get(Map.of()), response.servletResponse());

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertEquals("text/plain;charset=UTF-8", response.getContentType());
        assertEquals("hello", response.getBody());
    }

    /**
     * 没有 @ResponseBody 的 String 应该被理解为视图名。
     *
     * @throws Exception 反射或写响应失败时抛出
     */
    @Test
    void shouldExposeStringAsViewName() throws Exception {
        HttpServletRequest request = MockHttpServletRequestFactory.get(Map.of());
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handleReturnValue("students/list", handlerMethod("viewName"),
                request, response.servletResponse());

        ModelAndView modelAndView = (ModelAndView) request.getAttribute(ModelAndView.REQUEST_ATTRIBUTE);
        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertEquals("students/list", modelAndView.getViewName());
        assertEquals(modelAndView.getModel(), request.getAttribute(ModelAndView.MODEL_ATTRIBUTE));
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
         * 响应体字符串。
         *
         * @return 字符串
         */
        @ResponseBody
        String textBody() {
            return "hello";
        }

        /**
         * 视图名字符串。
         *
         * @return 视图名
         */
        String viewName() {
            return "students/list";
        }
    }
}
