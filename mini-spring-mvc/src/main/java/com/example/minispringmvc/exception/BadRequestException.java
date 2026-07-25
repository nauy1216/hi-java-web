package com.example.minispringmvc.exception;

/**
 * 请求参数错误异常。
 *
 * <p>例如必填参数缺失、参数类型转换失败等，都属于客户端请求不正确，
 * DispatcherServlet 会把它转换成 HTTP 400。</p>
 */
public class BadRequestException extends RuntimeException {
    /**
     * 创建请求错误异常。
     *
     * @param message 异常说明
     */
    public BadRequestException(String message) {
        // 把异常说明交给 RuntimeException 保存，后续可以通过 getMessage() 读取。
        super(message);
    }

    /**
     * 创建带原因的请求错误异常。
     *
     * @param message 异常说明
     * @param cause 原始异常
     */
    public BadRequestException(String message, Throwable cause) {
        // 同时保存异常说明和原始异常，方便定位真正失败原因。
        super(message, cause);
    }
}
