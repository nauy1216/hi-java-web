package com.example.minispringmvc.response;

import com.example.minispringmvc.handler.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 返回值处理器组合对象。
 *
 * <p>它内部保存多个 ReturnValueHandler，请求返回时按顺序查找第一个支持当前返回值的处理器。
 * 这样后续新增文件下载、重定向、异常响应等能力时，不需要改 DispatcherServlet 主流程。</p>
 */
public class ReturnValueHandlerComposite {
    private final List<ReturnValueHandler> handlers = new ArrayList<>();

    /**
     * 创建包含默认处理器的组合对象。
     *
     * @return 默认组合对象
     */
    public static ReturnValueHandlerComposite defaultHandlers() {
        return new ReturnValueHandlerComposite(
                new ModelAndViewReturnValueHandler(),
                new StringReturnValueHandler(),
                new JsonReturnValueHandler());
    }

    /**
     * 创建组合对象。
     *
     * @param handlers 返回值处理器
     */
    public ReturnValueHandlerComposite(ReturnValueHandler... handlers) {
        this.handlers.addAll(Arrays.asList(handlers));
    }

    /**
     * 处理 Controller 返回值。
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写响应失败时抛出
     */
    public void handleReturnValue(Object returnValue,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) throws IOException {
        if (returnValue == null) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }

        for (ReturnValueHandler handler : handlers) {
            if (handler.supportsReturnValue(returnValue, handlerMethod)) {
                handler.handleReturnValue(returnValue, handlerMethod, request, response);
                return;
            }
        }
        throw new IllegalStateException("No ReturnValueHandler for return value type: "
                + returnValue.getClass().getName());
    }
}
