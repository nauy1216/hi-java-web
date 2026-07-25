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
    // 保存一组返回值处理器，按添加顺序依次尝试。
    private final List<ReturnValueHandler> handlers = new ArrayList<>();

    /**
     * 创建包含默认处理器的组合对象。
     *
     * @return 默认组合对象
     */
    public static ReturnValueHandlerComposite defaultHandlers() {
        // 按处理优先级组装默认处理器：视图对象、字符串、JSON 对象。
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
        // 把构造器传入的数组追加到内部列表中。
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
        // Controller 返回 null 时，表示没有响应体。
        if (returnValue == null) {
            // HTTP 204 表示请求成功，但没有内容返回。
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            // 已经完成响应处理，直接返回。
            return;
        }

        // 遍历所有已注册的返回值处理器。
        for (ReturnValueHandler handler : handlers) {
            // 找到第一个支持当前返回值的处理器。
            if (handler.supportsReturnValue(returnValue, handlerMethod)) {
                // 委托具体处理器写响应或保存视图信息。
                handler.handleReturnValue(returnValue, handlerMethod, request, response);
                // 一个返回值只应该由一个处理器处理。
                return;
            }
        }
        // 没有任何处理器支持当前返回值类型，说明框架功能还没覆盖到。
        throw new IllegalStateException("No ReturnValueHandler for return value type: "
                + returnValue.getClass().getName());
    }
}
