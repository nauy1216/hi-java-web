package com.example.minispringmvc.binding;

import com.example.minispring.context.env.ConversionService;
import com.example.minispringmvc.annotation.RequestParam;
import com.example.minispringmvc.exception.BadRequestException;
import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Parameter;

/**
 * {@code @RequestParam} 参数解析器。
 *
 * <p>它负责从 {@link HttpServletRequest#getParameter(String)} 中读取字符串参数，
 * 再使用 mini-spring 的 ConversionService 转换成 Controller 方法声明的 Java 类型。</p>
 */
public class RequestParamMethodArgumentResolver implements MethodArgumentResolver {
    private final ConversionService conversionService;

    /**
     * 创建请求参数解析器。
     *
     * @param conversionService 类型转换服务
     */
    public RequestParamMethodArgumentResolver(ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    /**
     * 只有标注了 {@code @RequestParam} 的参数才由该解析器处理。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    public boolean supportsParameter(Parameter parameter) {
        return parameter.isAnnotationPresent(RequestParam.class);
    }

    /**
     * 从请求中解析并转换参数。
     *
     * @param parameter Controller 方法参数
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 参数值
     */
    @Override
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
        String rawValue = resolveRawValue(requestParam, request);
        if (rawValue == null) {
            return null;
        }
        try {
            return conversionService.convert(rawValue, parameter.getType());
        } catch (Exception ex) {
            throw new BadRequestException("Failed to convert request parameter '" + requestParam.value()
                    + "' to " + parameter.getType().getSimpleName(), ex);
        }
    }

    /**
     * 读取原始字符串参数。
     *
     * @param requestParam RequestParam 注解
     * @param request HTTP 请求
     * @return 原始字符串值
     */
    private String resolveRawValue(RequestParam requestParam, HttpServletRequest request) {
        String value = request.getParameter(requestParam.value());
        if (value != null) {
            return value;
        }
        if (!RequestParam.DEFAULT_NONE.equals(requestParam.defaultValue())) {
            return requestParam.defaultValue();
        }
        if (requestParam.required()) {
            throw new BadRequestException("Missing required request parameter: " + requestParam.value());
        }
        return null;
    }
}
