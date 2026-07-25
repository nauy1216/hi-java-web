package com.example.minispringmvc.exception;

/**
 * HTTP 请求方法不支持异常。
 *
 * <p>例如 Controller 只声明了 GET /hello，但浏览器发来 POST /hello，
 * 这时路径存在，只是请求方法不匹配，应该返回 405。</p>
 */
public class HttpRequestMethodNotSupportedException extends RuntimeException {
    /**
     * 创建请求方法不支持异常。
     *
     * @param message 异常说明
     */
    public HttpRequestMethodNotSupportedException(String message) {
        // 把方法不支持的说明交给 RuntimeException 保存。
        super(message);
    }
}
