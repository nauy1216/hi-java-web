package com.example.minispringmvc.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * HandlerAdapter 负责调用 Controller 方法。
 *
 * <p>HandlerMapping 只负责“找到谁来处理请求”，但真正怎么调用方法由 HandlerAdapter 负责。
 * 在真实 Spring MVC 中，这一层会处理复杂的参数绑定、返回值处理等逻辑。
 * 当前最小闭环先只支持无参数 Controller 方法。</p>
 */
public class HandlerAdapter {
    /**
     * 调用 Controller 方法。
     *
     * @param handlerMethod 请求对应的 Controller 方法信息
     * @param request 当前 HTTP 请求，最小闭环暂时不读取它
     * @param response 当前 HTTP 响应，最小闭环暂时不写它
     * @return Controller 方法返回值
     */
    public Object handle(HandlerMethod handlerMethod,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        if (handlerMethod.getMethod().getParameterCount() != 0) {
            throw new IllegalStateException("Minimal mini-spring-mvc only supports no-argument handler methods: "
                    + handlerMethod.getMethod());
        }
        return handlerMethod.invoke();
    }
}
