package com.example.minispringmvc.binding;

import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Parameter;

/**
 * Controller 方法参数解析器。
 *
 * <p>不同类型的参数来源不同：有的来自请求参数，有的来自路径变量，
 * 有的就是 Servlet 原生对象。把它们拆成多个解析器后，HandlerAdapter 不需要关心具体细节。</p>
 */
public interface MethodArgumentResolver {
    /**
     * 判断当前解析器是否支持某个方法参数。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    // 返回 true 表示当前解析器可以处理这个参数。
    boolean supportsParameter(Parameter parameter);

    /**
     * 解析参数值。
     *
     * @param parameter Controller 方法参数
     * @param handlerMethod 当前处理方法，路径变量等请求级元数据会放在这里
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 参数值
     */
    // 根据请求上下文解析出 Controller 方法调用时需要的参数值。
    Object resolveArgument(Parameter parameter,
                           HandlerMethod handlerMethod,
                           HttpServletRequest request,
                           HttpServletResponse response);
}
