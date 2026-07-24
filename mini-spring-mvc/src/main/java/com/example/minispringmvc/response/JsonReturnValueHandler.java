package com.example.minispringmvc.response;

import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JSON 返回值处理器。
 *
 * <p>当前教学版不引入 Jackson / Gson 等第三方包，而是使用一个很小的
 * {@link SimpleJsonSerializer} 覆盖常见学习场景：对象、集合、数组、Map、数字、布尔值和字符串。</p>
 */
public class JsonReturnValueHandler implements ReturnValueHandler {
    private final SimpleJsonSerializer serializer = new SimpleJsonSerializer();

    /**
     * 判断是否使用 JSON 输出。
     *
     * <p>这一版约定：非 String 且标注 {@code @ResponseBody} 的返回值，按 JSON 写入响应体。</p>
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法
     * @return 支持返回 true
     */
    @Override
    public boolean supportsReturnValue(Object returnValue, HandlerMethod handlerMethod) {
        return handlerMethod.isResponseBody()
                && !(returnValue instanceof String)
                && !ModelAndViewReturnValueHandler.isModelAndView(returnValue);
    }

    /**
     * 把返回值序列化成 JSON。
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写响应失败时抛出
     */
    @Override
    public void handleReturnValue(Object returnValue,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(serializer.toJson(returnValue));
    }
}
