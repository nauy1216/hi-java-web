package com.example.minispringmvc.response;

import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.view.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 字符串返回值处理器。
 *
 * <p>字符串在 MVC 中有两种常见含义：</p>
 *
 * <ol>
 *   <li>方法标注 {@code @ResponseBody}：字符串就是响应体内容</li>
 *   <li>方法没有标注 {@code @ResponseBody}：字符串先理解为视图名</li>
 * </ol>
 */
public class StringReturnValueHandler implements ReturnValueHandler {
    /**
     * 只处理 String 返回值。
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法
     * @return 支持返回 true
     */
    @Override
    public boolean supportsReturnValue(Object returnValue, HandlerMethod handlerMethod) {
        // 当前处理器只接收 String 类型的返回值。
        return returnValue instanceof String;
    }

    /**
     * 处理字符串返回值。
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
        // 把 Object 类型的返回值转换成字符串，方便后续写响应或创建视图名。
        String text = (String) returnValue;
        // 如果方法或类上有 @ResponseBody，字符串应该作为普通文本响应体输出。
        if (handlerMethod.isResponseBody()) {
            // 文本响应处理成功时返回 200。
            response.setStatus(HttpServletResponse.SC_OK);
            // 明确告诉客户端响应体是 UTF-8 编码的纯文本。
            response.setContentType("text/plain;charset=UTF-8");
            // 把字符串写入 HTTP 响应体。
            response.getWriter().write(text);
            // 响应体已经写完，结束处理。
            return;
        }

        // 没有 @ResponseBody 时，字符串被解释为视图名。
        ModelAndView modelAndView = new ModelAndView(text);
        // 把视图名包装成 ModelAndView 并保存到 request。
        ModelAndViewReturnValueHandler.exposeModelAndView(modelAndView, request, response);
    }
}
