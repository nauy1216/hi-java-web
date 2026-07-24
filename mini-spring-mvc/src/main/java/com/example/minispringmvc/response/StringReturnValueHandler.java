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
        String text = (String) returnValue;
        if (handlerMethod.isResponseBody()) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(text);
            return;
        }

        ModelAndView modelAndView = new ModelAndView(text);
        ModelAndViewReturnValueHandler.exposeModelAndView(modelAndView, request, response);
    }
}
