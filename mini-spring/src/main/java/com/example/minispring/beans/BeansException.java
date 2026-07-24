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
        super(message);
    }

    /**
     * 创建带原因的异常。
     *
     * @param message 异常说明
     * @param cause 原始异常
     */
    public BeansException(String message, Throwable cause) {
        super(message, cause);
    }
}
