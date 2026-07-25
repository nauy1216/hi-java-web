package com.example.minispringmvc.exception;

/**
 * 请求映射异常。
 *
 * <p>HandlerMapping 在启动阶段解析 Controller，如果发现重复路径、非法方法等问题，
 * 会抛出这个异常。它属于框架初始化阶段错误，应该尽早暴露给开发者。</p>
 */
public class HandlerMappingException extends RuntimeException {
    /**
     * 创建请求映射异常。
     *
     * @param message 异常说明
     */
    public HandlerMappingException(String message) {
        // 把映射错误说明交给 RuntimeException 保存。
        super(message);
    }
}
