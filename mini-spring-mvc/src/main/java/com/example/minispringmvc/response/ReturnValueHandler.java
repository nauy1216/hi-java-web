package com.example.minispringmvc.response;

import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Controller 返回值处理器。
 *
 * <p>HandlerAdapter 只负责调用 Controller 方法并拿到返回值。
 * 返回值究竟是写成普通文本、JSON，还是当成视图名，则交给 ReturnValueHandler 判断。</p>
 */
public interface ReturnValueHandler {
    /**
     * 判断当前处理器是否支持这个返回值。
     *
     * @param returnValue Controller 返回值，可能为 null
     * @param handlerMethod 当前 Controller 方法信息
     * @return 支持返回 true
     */
    boolean supportsReturnValue(Object returnValue, HandlerMethod handlerMethod);

    /**
     * 处理 Controller 返回值。
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法信息
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写响应失败时抛出
     */
    void handleReturnValue(Object returnValue,
                           HandlerMethod handlerMethod,
                           HttpServletRequest request,
                           HttpServletResponse response) throws IOException;
}
