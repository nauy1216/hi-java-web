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
public class ServletRequestResponseMethodArgumentResolver implements MethodArgumentResolver {
    /**
     * 判断参数是否是 Servlet 原生对象。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    public boolean supportsParameter(Parameter parameter) {
        Class<?> parameterType = parameter.getType();
        return HttpServletRequest.class.isAssignableFrom(parameterType)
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
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        Class<?> parameterType = parameter.getType();
        if (HttpServletRequest.class.isAssignableFrom(parameterType)) {
            return request;
        }
        return response;
    }
}
