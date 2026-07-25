package com.example.minispring.beans;

/**
 * mini-spring 统一运行时异常。
 */
public final class BeansException extends RuntimeException {
    /**
     * 创建异常。
     *
     * @param message 异常说明
     */
    public BeansException(String message) {
        // 把异常说明交给 RuntimeException 保存。
        super(message);
    }

    /**
     * 创建带原因的异常。
     *
     * @param message 异常说明
     * @param cause 原始异常
     */
    public BeansException(String message, Throwable cause) {
        // 同时保存异常说明和原始异常。
        super(message, cause);
    }
}
