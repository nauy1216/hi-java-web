package com.example.minispringmvc.binding;

import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Parameter;

/**
 * Servlet 原生对象参数解析器。
 *
 * <p>有时 Controller 方法希望直接拿到 request 或 response，例如读取 header、
 * 设置特殊响应头等。这个解析器就负责把当前请求对象直接传给 Controller。</p>
 */
// ServletRequestResponseMethodArgumentResolver 用于直接注入 Servlet 原生 request/response。
public class ServletRequestResponseMethodArgumentResolver implements MethodArgumentResolver {
    /**
     * 判断参数是否是 Servlet 原生对象。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    // 判断当前参数是否是 Servlet 原生对象。
    public boolean supportsParameter(Parameter parameter) {
        // 获取 Controller 方法参数声明的类型。
        Class<?> parameterType = parameter.getType();
        // 如果参数类型是 HttpServletRequest 或其子类型，就支持。
        return HttpServletRequest.class.isAssignableFrom(parameterType)
                // 如果参数类型是 HttpServletResponse 或其子类型，也支持。
                || HttpServletResponse.class.isAssignableFrom(parameterType);
    }

    /**
     * 返回当前请求或响应对象。
     *
     * @param parameter Controller 方法参数
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return request 或 response
     */
    @Override
    // 返回当前请求或响应对象。
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        // 获取 Controller 方法参数声明的类型。
        Class<?> parameterType = parameter.getType();
        // 如果参数需要 HttpServletRequest，就返回当前 request。
        if (HttpServletRequest.class.isAssignableFrom(parameterType)) {
            // 直接返回 Servlet 容器传入的 request 对象。
            return request;
        }
        // 否则当前解析器只剩 HttpServletResponse 这一种可能。
        return response;
    }
}
