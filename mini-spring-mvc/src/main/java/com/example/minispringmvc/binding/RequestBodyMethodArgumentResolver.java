package com.example.minispringmvc.binding;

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
 * <p>当前只支持把请求体读取成 String。这样可以先让学习者理解“请求体”和
 * “Controller 参数”的绑定关系，复杂 JSON 对象绑定留到后续扩展。</p>
 */
public class RequestBodyMethodArgumentResolver implements MethodArgumentResolver {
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
     * 读取整个请求体。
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
        if (parameter.getType() != String.class) {
            throw new BadRequestException("@RequestBody currently only supports String parameter: " + parameter);
        }
        try {
            return readBody(request);
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read request body", ex);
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
