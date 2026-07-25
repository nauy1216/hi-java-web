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
// PathVariableMethodArgumentResolver 专门处理 @PathVariable 参数。
public class PathVariableMethodArgumentResolver implements MethodArgumentResolver {
    // ConversionService 用于把路径中的字符串变量转换成 Integer 等目标类型。
    private final ConversionService conversionService;

    /**
     * 创建路径变量解析器。
     *
     * @param conversionService 类型转换服务
     */
    // 构造器接收 mini-spring 提供的类型转换服务。
    public PathVariableMethodArgumentResolver(ConversionService conversionService) {
        // 保存类型转换服务，后续解析路径变量时使用。
        this.conversionService = conversionService;
    }

    /**
     * 判断参数是否标注 {@code @PathVariable}。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    // 判断当前参数是否应该由该解析器处理。
    public boolean supportsParameter(Parameter parameter) {
        // 只有标注 @PathVariable 的参数才从路径模板变量读取。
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
    // 解析路径变量并转换成目标参数类型。
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        // 读取参数上的 @PathVariable 注解，拿到变量名。
        PathVariable pathVariable = parameter.getAnnotation(PathVariable.class);
        // 从 HandlerMethod 中读取 HandlerMapping 匹配出来的路径变量值。
        String rawValue = handlerMethod.getPathVariable(pathVariable.value());
        // 如果没有这个变量，说明路径模板和参数声明不一致。
        if (rawValue == null) {
            // 抛出 400 错误，提示路径变量缺失。
            throw new BadRequestException("Missing path variable: " + pathVariable.value());
        }
        // 路径变量也是字符串，转换成目标类型可能失败。
        try {
            // 使用 ConversionService 转成 Controller 参数声明的类型。
            return conversionService.convert(rawValue, parameter.getType());
        } catch (Exception ex) {
            // 转换失败说明 URL 中变量值不合法，返回 400。
            throw new BadRequestException("Failed to convert path variable '" + pathVariable.value()
                    + "' to " + parameter.getType().getSimpleName(), ex);
        }
    }
}
