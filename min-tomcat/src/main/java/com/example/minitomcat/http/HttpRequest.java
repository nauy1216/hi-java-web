package com.example.minitomcat.http;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * HTTP 请求对象。
 *
 * <p>它把原始字节流解析后的信息保存下来，提供给 Servlet 使用。为了保持简单，
 * 本项目只支持常用的 method、path、headers、parameters 和 body。</p>
 */
public final class HttpRequest {
    // 请求方法，例如 GET 或 POST。
    private final String method;

    // 原始请求目标，例如 /echo?name=codex。
    private final String requestTarget;

    // 不包含 query string 的路径，例如 /echo。
    private final String path;

    // 问号后面的原始查询字符串，例如 name=codex。
    private final String queryString;

    // HTTP 协议版本，例如 HTTP/1.1。
    private final String protocol;

    // Header 名统一转为小写，便于大小写不敏感查询。
    private final Map<String, String> headers;

    // 参数表同时包含 GET query 参数和 POST form 参数。
    private final Map<String, List<String>> parameters = new LinkedHashMap<>();

    // 请求体原始字节。本项目按 UTF-8 提供 getBody()。
    private final byte[] body;

    /**
     * 创建 HTTP 请求对象。
     *
     * <p>构造器是包级可见，只允许 HTTP 解析器创建请求，避免业务代码绕过解析流程。</p>
     *
     * @param method 请求方法
     * @param requestTarget 原始请求目标
     * @param path 解码后的请求路径
     * @param queryString 原始 query string
     * @param protocol HTTP 协议版本
     * @param headers 请求头
     * @param body 请求体字节
     */
    HttpRequest(String method,
                String requestTarget,
                String path,
                String queryString,
                String protocol,
                Map<String, String> headers,
                byte[] body) {
        this.method = method;
        this.requestTarget = requestTarget;
        this.path = path;
        this.queryString = queryString;
        this.protocol = protocol;
        this.headers = headers;
        this.body = body;
    }

    /**
     * 获取请求方法。
     *
     * @return GET 或 POST
     */
    public String getMethod() {
        return method;
    }

    /**
     * 获取原始请求目标。
     *
     * @return 例如 {@code /echo?name=codex}
     */
    public String getRequestTarget() {
        return requestTarget;
    }

    /**
     * 获取请求路径。
     *
     * @return 不包含 query string 的路径，例如 {@code /echo}
     */
    public String getPath() {
        return path;
    }

    /**
     * 获取原始 query string。
     *
     * @return 问号后的字符串；没有 query 时返回空字符串
     */
    public String getQueryString() {
        return queryString;
    }

    /**
     * 获取 HTTP 协议版本。
     *
     * @return 例如 {@code HTTP/1.1}
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 按名称获取请求头。
     *
     * @param name Header 名称，大小写不敏感
     * @return Header 值；不存在时返回 {@code null}
     */
    public String getHeader(String name) {
        if (name == null) {
            return null;
        }
        // HTTP Header 名大小写不敏感，所以查询时同样转小写。
        return headers.get(name.toLowerCase(Locale.ROOT));
    }

    /**
     * 获取所有请求头。
     *
     * @return 不可修改的 Header 映射
     */
    public Map<String, String> getHeaders() {
        return Collections.unmodifiableMap(headers);
    }

    /**
     * 获取指定参数的第一个值。
     *
     * @param name 参数名
     * @return 第一个参数值；不存在时返回 {@code null}
     */
    public String getParameter(String name) {
        List<String> values = parameters.get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        // 与 Servlet API 类似，getParameter 返回第一个值。
        return values.get(0);
    }

    /**
     * 获取指定参数的所有值。
     *
     * @param name 参数名
     * @return 参数值列表；不存在时返回空列表
     */
    public List<String> getParameterValues(String name) {
        List<String> values = parameters.get(name);
        if (values == null) {
            return List.of();
        }
        return Collections.unmodifiableList(values);
    }

    /**
     * 获取所有请求参数。
     *
     * @return 不可修改的参数快照
     */
    public Map<String, List<String>> getParameters() {
        // 返回不可变快照，避免 Servlet 直接修改请求内部状态。
        Map<String, List<String>> snapshot = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : parameters.entrySet()) {
            snapshot.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(snapshot);
    }

    /**
     * 以 UTF-8 字符串形式获取请求体。
     *
     * @return 请求体文本
     */
    public String getBody() {
        return new String(body, StandardCharsets.UTF_8);
    }

    /**
     * 获取请求体原始字节。
     *
     * @return 请求体字节数组副本
     */
    public byte[] getBodyBytes() {
        return body.clone();
    }

    /**
     * 添加解析出的请求参数。
     *
     * <p>该方法只供解析器使用，所以保持包级可见。</p>
     *
     * @param name 参数名
     * @param value 参数值
     */
    void addParameter(String name, String value) {
        // 同名参数可能出现多次，例如 ?tag=java&tag=web。
        parameters.computeIfAbsent(name, ignored -> new ArrayList<>()).add(value);
    }
}
