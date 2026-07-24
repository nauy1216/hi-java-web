package com.example.minispringmvc.handler;

import com.example.minispringmvc.annotation.RequestMethod;

/**
 * 请求映射接口。
 *
 * <p>它的职责是根据“请求方法 + 请求路径”找到对应的 Controller 方法。</p>
 */
public interface HandlerMapping {
    /**
     * 查找请求处理方法。
     *
     * @param requestMethod HTTP 请求方法
     * @param path 请求路径
     * @return 匹配到的 HandlerMethod
     */
    HandlerMethod getHandler(RequestMethod requestMethod, String path);
}
