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
// RequestParamMethodArgumentResolver 专门处理 @RequestParam 参数。
public class RequestParamMethodArgumentResolver implements MethodArgumentResolver {
    // ConversionService 用于把 query string 的字符串值转换成 Integer、Long 等类型。
    private final ConversionService conversionService;

    /**
     * 创建请求参数解析器。
     *
     * @param conversionService 类型转换服务
     */
    // 构造器接收 mini-spring 提供的类型转换服务。
    public RequestParamMethodArgumentResolver(ConversionService conversionService) {
        // 保存类型转换服务，后续解析参数时使用。
        this.conversionService = conversionService;
    }

    /**
     * 只有标注了 {@code @RequestParam} 的参数才由该解析器处理。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    // 判断当前参数是否应该由该解析器处理。
    public boolean supportsParameter(Parameter parameter) {
        // 只有标注 @RequestParam 的参数才从 query string 读取。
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
    // 解析 @RequestParam 参数值。
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        // 读取参数上的 @RequestParam 注解配置。
        RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
        // 根据注解配置从 request 中读取原始字符串值。
        String rawValue = resolveRawValue(requestParam, request);
        // 如果原始值为 null，说明参数非必填且请求没有传。
        if (rawValue == null) {
            // 可选参数缺失时返回 null。
            return null;
        }
        // 类型转换可能失败，例如 age=abc 转成 Integer。
        try {
            // 把字符串值转换成 Controller 参数声明的目标类型。
            return conversionService.convert(rawValue, parameter.getType());
        } catch (Exception ex) {
            // 转换失败属于客户端参数错误，返回 400。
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
    // 读取 query string 中的原始字符串参数。
    private String resolveRawValue(RequestParam requestParam, HttpServletRequest request) {
        // 使用 Servlet API 根据参数名获取字符串值。
        String value = request.getParameter(requestParam.value());
        // 如果请求中传了该参数，直接返回它。
        if (value != null) {
            // 返回客户端传入的真实参数值。
            return value;
        }
        // 如果请求没传，但注解配置了 defaultValue，就使用默认值。
        if (!RequestParam.DEFAULT_NONE.equals(requestParam.defaultValue())) {
            // 返回注解上的默认值。
            return requestParam.defaultValue();
        }
        // 如果没有默认值，并且参数是 required=true，就应该报错。
        if (requestParam.required()) {
            // 抛出 400 错误，提示缺少必填参数。
            throw new BadRequestException("Missing required request parameter: " + requestParam.value());
        }
        // 参数非必填且没有默认值时，返回 null。
        return null;
    }
}
