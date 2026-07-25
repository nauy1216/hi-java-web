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
// HandlerAdapter 是调用 Controller 方法的适配器。
public class HandlerAdapter {
    // 保存所有参数解析器，后续调用 Controller 前会逐个参数找解析器。
    private final List<MethodArgumentResolver> argumentResolvers = new ArrayList<>();

    /**
     * 使用默认类型转换服务创建 HandlerAdapter。
     *
     * <p>这个构造器主要方便单元测试直接创建对象。真正由 DispatcherServlet 初始化时，
     * 会传入 mini-spring 容器中的 ConversionService。</p>
     */
    // 无参构造器用于测试或简单场景。
    public HandlerAdapter() {
        // 使用默认类型转换服务初始化当前适配器。
        this(new DefaultConversionService());
    }

    /**
     * 使用指定类型转换服务创建 HandlerAdapter。
     *
     * @param conversionService mini-spring 中的类型转换服务
     */
    // 带 ConversionService 的构造器用于 DispatcherServlet 初始化时传入 mini-spring 容器中的转换服务。
    public HandlerAdapter(ConversionService conversionService) {
        // 第一个解析器负责把 HttpServletRequest / HttpServletResponse 直接注入方法参数。
        argumentResolvers.add(new ServletRequestResponseMethodArgumentResolver());
        // 第二个解析器负责解析 @PathVariable 参数，并使用 ConversionService 做类型转换。
        argumentResolvers.add(new PathVariableMethodArgumentResolver(conversionService));
        // 第三个解析器负责解析 @RequestParam 参数，并使用 ConversionService 做类型转换。
        argumentResolvers.add(new RequestParamMethodArgumentResolver(conversionService));
        // 第四个解析器负责读取 @RequestBody 请求体，并支持 Jackson 对象绑定。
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
    // 处理一次 Controller 方法调用。
    public Object handle(HandlerMethod handlerMethod,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        // 先根据 Controller 方法签名解析所有参数值。
        Object[] args = resolveArguments(handlerMethod, request, response);
        // 再通过 HandlerMethod 反射调用真正的 Controller 方法。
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
    // 解析 Controller 方法需要的所有参数。
    private Object[] resolveArguments(HandlerMethod handlerMethod,
                                      HttpServletRequest request,
                                      HttpServletResponse response) {
        // 从反射 Method 中拿到所有参数描述，包括参数类型和注解。
        Parameter[] parameters = handlerMethod.getMethod().getParameters();
        // 创建和参数数量一样长的数组，用于保存最终要传给 Controller 的参数值。
        Object[] args = new Object[parameters.length];
        // 从第一个参数开始逐个解析。
        for (int i = 0; i < parameters.length; i++) {
            // 解析当前参数，并放到相同下标的位置。
            args[i] = resolveArgument(parameters[i], handlerMethod, request, response);
        }
        // 返回完整参数数组，供反射调用 Controller 方法使用。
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
    // 解析单个 Controller 方法参数。
    private Object resolveArgument(Parameter parameter,
                                   HandlerMethod handlerMethod,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        // 依次询问每个参数解析器是否支持当前参数。
        for (MethodArgumentResolver resolver : argumentResolvers) {
            // 如果当前解析器支持这个参数，就交给它解析。
            if (resolver.supportsParameter(parameter)) {
                // 返回解析出来的参数值，例如 query 参数、路径变量、请求体对象等。
                return resolver.resolveArgument(parameter, handlerMethod, request, response);
            }
        }
        // 没有任何解析器支持这个参数时，说明 Controller 方法写法超出了当前框架能力。
        throw new IllegalStateException("No MethodArgumentResolver for parameter: " + parameter);
    }
}
