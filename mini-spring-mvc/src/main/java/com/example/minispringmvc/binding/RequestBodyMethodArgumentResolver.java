package com.example.minispringmvc.binding;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.minispringmvc.annotation.RequestBody;
import com.example.minispringmvc.exception.BadRequestException;
import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Parameter;

/**
 * {@code @RequestBody} 参数解析器。
 *
 * <p>它负责把 HTTP 请求体绑定到 Controller 方法参数：</p>
 *
 * <ul>
 *   <li>参数类型是 {@code String}：直接返回原始请求体</li>
 *   <li>参数类型是普通 Java 对象：使用 Jackson 把 JSON 反序列化成目标类型</li>
 * </ul>
 */
public class RequestBodyMethodArgumentResolver implements MethodArgumentResolver {
    private final ObjectMapper objectMapper = createObjectMapper();

    /**
     * 创建用于请求体绑定的 ObjectMapper。
     *
     * <p>这里开启字段可见性，是为了让学习项目中的简单 DTO 即使没有 setter，
     * 也可以像标准 Spring MVC 项目一样被 JSON 请求体绑定。</p>
     *
     * @return ObjectMapper
     */
    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        return mapper;
    }

    /**
     * 判断参数是否标注 {@code @RequestBody}。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    public boolean supportsParameter(Parameter parameter) {
        return parameter.isAnnotationPresent(RequestBody.class);
    }

    /**
     * 读取整个请求体并转换成目标参数类型。
     *
     * @param parameter Controller 方法参数
     * @param handlerMethod 当前处理方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 请求体字符串
     */
    @Override
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        try {
            String body = readBody(request);
            if (parameter.getType() == String.class) {
                return body;
            }
            if (body.isBlank()) {
                throw new BadRequestException("Request body is required for parameter: " + parameter);
            }
            return readJsonBody(body, parameter);
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read request body", ex);
        }
    }

    /**
     * 使用 Jackson 把 JSON 请求体转换成 Controller 参数类型。
     *
     * @param body 原始 JSON 请求体
     * @param parameter Controller 方法参数
     * @return 反序列化后的 Java 对象
     */
    private Object readJsonBody(String body, Parameter parameter) {
        try {
            return objectMapper.readValue(body, parameter.getType());
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Failed to bind request body to "
                    + parameter.getType().getSimpleName(), ex);
        }
    }

    /**
     * 从 request reader 中读取所有文本。
     *
     * @param request HTTP 请求
     * @return 请求体
     * @throws IOException 读取失败时抛出
     */
    private String readBody(HttpServletRequest request) throws IOException {
        BufferedReader reader = request.getReader();
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (body.length() > 0) {
                body.append('\n');
            }
            body.append(line);
        }
        return body.toString();
    }
}
