package com.example.minispringmvc.exception;

/**
 * 找不到请求处理器异常。
 *
 * <p>当没有任何 Controller 方法能够处理当前请求路径时，DispatcherServlet 会捕获该异常，
 * 并把它转换成 HTTP 404 响应。</p>
 */
public class NoHandlerFoundException extends RuntimeException {
    /**
     * 创建找不到处理器异常。
     *
     * @param message 异常说明
     */
    public NoHandlerFoundException(String message) {
        // 把找不到处理器的说明交给 RuntimeException 保存。
        super(message);
    }
}
