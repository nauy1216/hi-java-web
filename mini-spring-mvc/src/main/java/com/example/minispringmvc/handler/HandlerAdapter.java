package com.example.minispringmvc.handler;

import com.example.minispring.context.env.ConversionService;
import com.example.minispring.context.env.DefaultConversionService;
import com.example.minispringmvc.binding.MethodArgumentResolver;
import com.example.minispringmvc.binding.PathVariableMethodArgumentResolver;
import com.example.minispringmvc.binding.RequestBodyMethodArgumentResolver;
import com.example.minispringmvc.binding.RequestParamMethodArgumentResolver;
import com.example.minispringmvc.binding.ServletRequestResponseMethodArgumentResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

/**
 * HandlerAdapter 负责调用 Controller 方法。
 *
 * <p>HandlerMapping 只负责“找到谁来处理请求”，但真正怎么调用方法由 HandlerAdapter 负责。
 * 在真实 Spring MVC 中，这一层会处理复杂的参数绑定、返回值处理等逻辑。
 * 当前阶段支持 {@code @RequestParam} 和 Servlet 原生对象注入。</p>
 */
public class HandlerAdapter {
    private final List<MethodArgumentResolver> argumentResolvers = new ArrayList<>();

    /**
     * 使用默认类型转换服务创建 HandlerAdapter。
     *
     * <p>这个构造器主要方便单元测试直接创建对象。真正由 DispatcherServlet 初始化时，
     * 会传入 mini-spring 容器中的 ConversionService。</p>
     */
    public HandlerAdapter() {
        this(new DefaultConversionService());
    }

    /**
     * 使用指定类型转换服务创建 HandlerAdapter。
     *
     * @param conversionService mini-spring 中的类型转换服务
     */
    public HandlerAdapter(ConversionService conversionService) {
        argumentResolvers.add(new ServletRequestResponseMethodArgumentResolver());
        argumentResolvers.add(new PathVariableMethodArgumentResolver(conversionService));
        argumentResolvers.add(new RequestParamMethodArgumentResolver(conversionService));
        argumentResolvers.add(new RequestBodyMethodArgumentResolver());
    }

    /**
     * 调用 Controller 方法。
     *
     * @param handlerMethod 请求对应的 Controller 方法信息
     * @param request 当前 HTTP 请求，用于解析请求参数或直接注入到方法参数
     * @param response 当前 HTTP 响应，可以直接注入到方法参数
     * @return Controller 方法返回值
     */
    public Object handle(HandlerMethod handlerMethod,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        Object[] args = resolveArguments(handlerMethod, request, response);
        return handlerMethod.invoke(args);
    }

    /**
     * 解析 Controller 方法参数。
     *
     * <p>每个参数都会依次交给 MethodArgumentResolver 判断是否支持。
     * 第一个支持该参数的解析器负责返回真实参数值。</p>
     *
     * @param handlerMethod 当前处理方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 方法参数值数组
     */
    private Object[] resolveArguments(HandlerMethod handlerMethod,
                                      HttpServletRequest request,
                                      HttpServletResponse response) {
        Parameter[] parameters = handlerMethod.getMethod().getParameters();
        Object[] args = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            args[i] = resolveArgument(parameters[i], handlerMethod, request, response);
        }
        return args;
    }

    /**
     * 解析单个方法参数。
     *
     * @param parameter 方法参数
     * @param handlerMethod 当前处理方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 参数值
     */
    private Object resolveArgument(Parameter parameter,
                                   HandlerMethod handlerMethod,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        for (MethodArgumentResolver resolver : argumentResolvers) {
            if (resolver.supportsParameter(parameter)) {
                return resolver.resolveArgument(parameter, handlerMethod, request, response);
            }
        }
        throw new IllegalStateException("No MethodArgumentResolver for parameter: " + parameter);
    }
}
