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
// RequestBodyMethodArgumentResolver 专门处理标注了 @RequestBody 的 Controller 参数。
public class RequestBodyMethodArgumentResolver implements MethodArgumentResolver {
    // Jackson ObjectMapper 负责把 JSON 字符串反序列化成 Java 对象。
    private final ObjectMapper objectMapper = createObjectMapper();

    /**
     * 创建用于请求体绑定的 ObjectMapper。
     *
     * <p>这里开启字段可见性，是为了让学习项目中的简单 DTO 即使没有 setter，
     * 也可以像标准 Spring MVC 项目一样被 JSON 请求体绑定。</p>
     *
     * @return ObjectMapper
     */
    // 创建并配置 Jackson ObjectMapper。
    private ObjectMapper createObjectMapper() {
        // 创建 Jackson 的核心 JSON 处理对象。
        ObjectMapper mapper = new ObjectMapper();
        // 允许 Jackson 直接访问字段，即使 DTO 没有 setter 也能绑定。
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        // 返回配置好的 ObjectMapper。
        return mapper;
    }

    /**
     * 判断参数是否标注 {@code @RequestBody}。
     *
     * @param parameter Controller 方法参数
     * @return 支持返回 true
     */
    @Override
    // 判断当前参数是否应该由该解析器处理。
    public boolean supportsParameter(Parameter parameter) {
        // 只要参数上标注了 @RequestBody，就由当前解析器处理。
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
    // 把 HTTP 请求体解析成 Controller 方法参数值。
    public Object resolveArgument(Parameter parameter,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        // 捕获底层 Reader 的 IOException，并转换成 MVC 层的 400 错误。
        try {
            // 从 request 中读取完整请求体文本。
            String body = readBody(request);
            // 如果 Controller 参数类型是 String，就保持原样返回 body。
            if (parameter.getType() == String.class) {
                // 返回原始请求体，适合学习或手动解析场景。
                return body;
            }
            // 如果目标类型不是 String，空 body 无法绑定成对象。
            if (body.isBlank()) {
                // 抛出 BadRequestException，DispatcherServlet 会转换成 HTTP 400。
                throw new BadRequestException("Request body is required for parameter: " + parameter);
            }
            // 使用 Jackson 把 JSON 请求体绑定成参数声明的 Java 类型。
            return readJsonBody(body, parameter);
        } catch (IOException ex) {
            // 读取请求体失败时，返回 400，而不是把底层 IOException 暴露出去。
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
    // 使用 Jackson 读取 JSON 请求体。
    private Object readJsonBody(String body, Parameter parameter) {
        // Jackson 解析 JSON 可能因为格式错误、字段类型不匹配等失败。
        try {
            // 按 Controller 参数类型反序列化，例如 StudentCreateRequest.class。
            return objectMapper.readValue(body, parameter.getType());
        } catch (JsonProcessingException ex) {
            // JSON 绑定失败属于客户端请求错误，因此转换成 BadRequestException。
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
    // 从 HttpServletRequest 中读取完整 body。
    private String readBody(HttpServletRequest request) throws IOException {
        // Servlet API 通过 Reader 暴露文本请求体。
        BufferedReader reader = request.getReader();
        // 使用 StringBuilder 累积所有行。
        StringBuilder body = new StringBuilder();
        // 保存当前读取到的一行文本。
        String line;
        // 循环读取，直到 Reader 返回 null 表示结束。
        while ((line = reader.readLine()) != null) {
            // 如果前面已经读过内容，说明当前不是第一行，需要补回换行符。
            if (body.length() > 0) {
                // 保留原请求体中的换行结构。
                body.append('\n');
            }
            // 把当前行追加到请求体缓冲区。
            body.append(line);
        }
        // 返回完整请求体字符串。
        return body.toString();
    }
}
