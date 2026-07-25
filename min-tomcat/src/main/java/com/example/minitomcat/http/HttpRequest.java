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
        // 保存请求方法。
        this.method = method;
        // 保存原始请求目标。
        this.requestTarget = requestTarget;
        // 保存解码后的路径。
        this.path = path;
        // 保存原始 query string。
        this.queryString = queryString;
        // 保存 HTTP 协议版本。
        this.protocol = protocol;
        // 保存请求头 Map。
        this.headers = headers;
        // 保存请求体字节。
        this.body = body;
    }

    /**
     * 获取请求方法。
     *
     * @return GET 或 POST
     */
    public String getMethod() {
        // 返回请求方法。
        return method;
    }

    /**
     * 获取原始请求目标。
     *
     * @return 例如 {@code /echo?name=codex}
     */
    public String getRequestTarget() {
        // 返回原始请求目标。
        return requestTarget;
    }

    /**
     * 获取请求路径。
     *
     * @return 不包含 query string 的路径，例如 {@code /echo}
     */
    public String getPath() {
        // 返回不含 query string 的请求路径。
        return path;
    }

    /**
     * 获取原始 query string。
     *
     * @return 问号后的字符串；没有 query 时返回空字符串
     */
    public String getQueryString() {
        // 返回原始 query string。
        return queryString;
    }

    /**
     * 获取 HTTP 协议版本。
     *
     * @return 例如 {@code HTTP/1.1}
     */
    public String getProtocol() {
        // 返回 HTTP 协议版本。
        return protocol;
    }

    /**
     * 按名称获取请求头。
     *
     * @param name Header 名称，大小写不敏感
     * @return Header 值；不存在时返回 {@code null}
     */
    public String getHeader(String name) {
        // null Header 名没有意义，直接返回 null。
        if (name == null) {
            // 返回 null 表示没有这个请求头。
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
        // 返回只读 Header Map，避免业务代码修改请求对象内部状态。
        return Collections.unmodifiableMap(headers);
    }

    /**
     * 获取指定参数的第一个值。
     *
     * @param name 参数名
     * @return 第一个参数值；不存在时返回 {@code null}
     */
    public String getParameter(String name) {
        // 取出参数名对应的所有值。
        List<String> values = parameters.get(name);
        // 参数不存在或没有值时返回 null。
        if (values == null || values.isEmpty()) {
            // 返回 null 模拟 Servlet API 常见行为。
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
        // 取出参数名对应的所有值。
        List<String> values = parameters.get(name);
        // 参数不存在时返回空列表。
        if (values == null) {
            // 返回不可变空列表。
            return List.of();
        }
        // 返回只读参数值列表。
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
        // 遍历内部参数表。
        for (Map.Entry<String, List<String>> entry : parameters.entrySet()) {
            // 每个参数值列表也包装成只读列表。
            snapshot.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        // 返回只读 Map。
        return Collections.unmodifiableMap(snapshot);
    }

    /**
     * 以 UTF-8 字符串形式获取请求体。
     *
     * @return 请求体文本
     */
    public String getBody() {
        // 把请求体字节按 UTF-8 转成字符串。
        return new String(body, StandardCharsets.UTF_8);
    }

    /**
     * 获取请求体原始字节。
     *
     * @return 请求体字节数组副本
     */
    public byte[] getBodyBytes() {
        // 返回副本，避免业务代码修改内部 byte[]。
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
