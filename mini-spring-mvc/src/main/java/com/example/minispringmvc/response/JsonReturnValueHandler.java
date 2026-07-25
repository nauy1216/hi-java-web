package com.example.minispringmvc.response;

import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JSON 返回值处理器。
 *
 * <p>当前使用 Jackson 处理对象、集合、数组、Map、数字、布尔值和字符串等 JSON 输出。</p>
 */
public class JsonReturnValueHandler implements ReturnValueHandler {
    // 持有 JSON 序列化器，把 Controller 返回的对象转换为 JSON 文本。
    private final JacksonJsonSerializer serializer = new JacksonJsonSerializer();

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
        // 只有 @ResponseBody 场景才应该直接写 JSON 响应体。
        return handlerMethod.isResponseBody()
                // String 返回值交给 StringReturnValueHandler 处理，避免字符串被加上 JSON 引号。
                && !(returnValue instanceof String)
                // ModelAndView 是视图模型，不应该被当成普通 JSON 对象返回。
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
        // JSON 响应处理成功时返回 200。
        response.setStatus(HttpServletResponse.SC_OK);
        // 明确告诉客户端响应体是 UTF-8 编码的 JSON。
        response.setContentType("application/json;charset=UTF-8");
        // 序列化返回值并写入 HTTP 响应体。
        response.getWriter().write(serializer.toJson(returnValue));
    }
}
