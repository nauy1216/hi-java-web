package com.example.minispringmvc.binding;

import com.example.minispring.context.env.ConversionService;
import com.example.minispringmvc.annotation.PathVariable;
import com.example.minispringmvc.exception.BadRequestException;
import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Parameter;

/**
 * {@code @PathVariable} 参数解析器。
 *
 * <p>路径变量不是来自 query string，而是来自 URL 模板。
 * 例如 {@code /students/{id}} 匹配 {@code /students/1} 后，
 * HandlerMapping 会先把 {@code id=1} 保存到 HandlerMethod，
 * 这里再负责读取并转换成目标 Java 类型。</p>
 */
public class PathVariableMethodArgumentResolver implements MethodArgumentResolver {
    private final ConversionService conversionService;

    /**
     * 创建路径变量解析器。
     *
     * @param conversionService 类型转换服务
     */
    public PathVariableMethodArgumentResolver(ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    /**
     * 判断参数是否标注 {@code @PathVariable}。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    public boolean supportsParameter(Parameter parameter) {
        return parameter.isAnnotationPresent(PathVariable.class);
    }

    /**
     * 解析路径变量。
     *
     * @param parameter Controller 方法参数
     * @param handlerMethod 当前处理方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 参数值
     */
    @Override
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        PathVariable pathVariable = parameter.getAnnotation(PathVariable.class);
        String rawValue = handlerMethod.getPathVariable(pathVariable.value());
        if (rawValue == null) {
            throw new BadRequestException("Missing path variable: " + pathVariable.value());
        }
        try {
            return conversionService.convert(rawValue, parameter.getType());
        } catch (Exception ex) {
            throw new BadRequestException("Failed to convert path variable '" + pathVariable.value()
                    + "' to " + parameter.getType().getSimpleName(), ex);
        }
    }
}
