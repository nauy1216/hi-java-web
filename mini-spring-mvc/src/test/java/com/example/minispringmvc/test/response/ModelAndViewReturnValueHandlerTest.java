package com.example.minispringmvc.test.response;

import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.response.ModelAndViewReturnValueHandler;
import com.example.minispringmvc.test.fixture.MockHttpServletRequestFactory;
import com.example.minispringmvc.test.fixture.MockHttpServletResponse;
import com.example.minispringmvc.view.ModelAndView;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * ModelAndViewReturnValueHandler 测试。
 *
 * <p>当前阶段只验证 ModelAndView 能被放入 request，真正页面渲染交给第 6 阶段。</p>
 */
class ModelAndViewReturnValueHandlerTest {
    private final ModelAndViewReturnValueHandler handler = new ModelAndViewReturnValueHandler();

    /**
     * 应该把 ModelAndView 保存到 request 属性中。
     *
     * @throws Exception 反射失败时抛出
     */
    @Test
    void shouldExposeModelAndViewToRequest() throws Exception {
        HttpServletRequest request = MockHttpServletRequestFactory.get(Map.of());
        MockHttpServletResponse response = new MockHttpServletResponse();
        ModelAndView modelAndView = new ModelAndView("students/list").addObject("name", "Tom");

        handler.handleReturnValue(modelAndView, handlerMethod("modelAndView"),
                request, response.servletResponse());

        assertEquals(HttpServletResponse.SC_OK, response.getStatus());
        assertSame(modelAndView, request.getAttribute(ModelAndView.REQUEST_ATTRIBUTE));
        assertEquals("students/list", request.getAttribute(ModelAndView.VIEW_NAME_ATTRIBUTE));
        assertEquals(Map.of("name", "Tom"), request.getAttribute(ModelAndView.MODEL_ATTRIBUTE));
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
         * ModelAndView 样本。
         *
         * @return ModelAndView
         */
        ModelAndView modelAndView() {
            return new ModelAndView("students/list");
        }
    }
}
