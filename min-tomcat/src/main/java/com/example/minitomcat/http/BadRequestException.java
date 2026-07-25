package com.example.minitomcat.http;

import java.io.IOException;

/**
 * 表示客户端请求格式错误。
 *
 * <p>把它单独建成异常类型，是为了在 Processor 中区分“用户请求有问题”
 * 和“服务器内部代码异常”，从而分别返回 400 或 500。</p>
 */
public final class BadRequestException extends IOException {
    /**
     * 创建一个 400 Bad Request 对应的异常。
     *
     * @param message 返回给客户端或写入日志的错误说明
     */
    public BadRequestException(String message) {
        // 把错误说明交给 IOException 保存。
        super(message);
    }
}
