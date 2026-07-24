package com.example.minispringmvc.annotation;

/**
 * HTTP 请求方法枚举。
 *
 * <p>当前最小 MVC 闭环只支持 GET 和 POST，正好对应学习项目最常见的两类请求。</p>
 */
public enum RequestMethod {
    /**
     * GET 请求，通常用于查询数据。
     */
    GET,

    /**
     * POST 请求，通常用于提交数据。
     */
    POST
}
