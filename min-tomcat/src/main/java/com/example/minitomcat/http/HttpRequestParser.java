package com.example.minitomcat.http;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * HTTP 请求解析器。
 *
 * <p>HTTP/1.1 报文大致结构如下：</p>
 *
 * <pre>
 * GET /echo?name=codex HTTP/1.1
 * Host: localhost:8080
 *
 * body...
 * </pre>
 *
 * <p>本解析器只实现学习项目需要的最小能力：请求行、Header、Content-Length
 * 指定的 Body、GET query 参数、POST form 参数。</p>
 */
public final class HttpRequestParser {
    // 限制单行长度，避免恶意请求导致内存无限增长。
    private static final int MAX_LINE_LENGTH = 8192;

    /**
     * 从输入流解析一个 HTTP 请求。
     *
     * @param input Socket 输入流
     * @return 解析后的请求对象；如果客户端没有发送任何内容则返回 {@code null}
     * @throws IOException 读取失败或请求格式不合法时抛出
     */
    public HttpRequest parse(InputStream input) throws IOException {
        // 第一行是请求行，例如：GET /echo?name=codex HTTP/1.1
        String requestLine = readLine(input);
        if (requestLine == null || requestLine.isBlank()) {
            return null;
        }

        // 请求行必须被空格分成三段：method、request-target、protocol。
        String[] requestParts = requestLine.split(" ", 3);
        if (requestParts.length != 3) {
            throw new BadRequestException("Invalid request line: " + requestLine);
        }

        String method = requestParts[0].toUpperCase(Locale.ROOT);
        String requestTarget = requestParts[1];
        String protocol = requestParts[2];
        if (!"GET".equals(method) && !"POST".equals(method)) {
            throw new BadRequestException("Only GET and POST are supported");
        }

        // Header 紧跟在请求行后，直到空行为止。
        Map<String, String> headers = readHeaders(input);

        // Body 长度由 Content-Length 决定。本项目不实现 chunked 传输。
        int contentLength = parseContentLength(headers.get("content-length"));
        byte[] body = readBody(input, contentLength);

        // request-target 可能是 /path，也可能是 /path?name=value。
        String rawPath = requestTarget;
        String queryString = "";
        int queryStart = requestTarget.indexOf('?');
        if (queryStart >= 0) {
            rawPath = requestTarget.substring(0, queryStart);
            queryString = requestTarget.substring(queryStart + 1);
        }

        // URL 中可能包含 %E4%B8%AD%E6%96%87 这类编码，需要解码成正常字符串。
        String path = decode(rawPath.isBlank() ? "/" : rawPath);
        HttpRequest request = new HttpRequest(method, requestTarget, path, queryString, protocol, headers, body);

        // 解析 GET query 参数。
        readParameters(queryString, request);

        String contentType = headers.getOrDefault("content-type", "");
        if ("POST".equals(method) && contentType.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded")) {
            // 解析 HTML 表单最常见的 POST 格式：name=codex&lang=java。
            readParameters(new String(body, StandardCharsets.UTF_8), request);
        }

        return request;
    }

    /**
     * 读取 HTTP Header 区域。
     *
     * <p>Header 区域由多行 {@code Name: value} 组成，直到遇到空行为止。</p>
     *
     * @param input Socket 输入流
     * @return Header 名和值组成的 Map，Header 名统一为小写
     * @throws IOException 读取失败或 Header 格式错误时抛出
     */
    private static Map<String, String> readHeaders(InputStream input) throws IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        String line;
        while ((line = readLine(input)) != null && !line.isEmpty()) {
            // Header 格式：Name: value。
            int separator = line.indexOf(':');
            if (separator <= 0) {
                throw new BadRequestException("Invalid header line: " + line);
            }

            // Header 名统一小写，方便后续查询 content-length/content-type。
            String name = line.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            String value = line.substring(separator + 1).trim();
            headers.put(name, value);
        }
        return headers;
    }

    /**
     * 解析 Content-Length。
     *
     * @param value Header 中的 Content-Length 字符串
     * @return 请求体字节长度；没有该 Header 时返回 0
     * @throws BadRequestException Content-Length 不是合法非负整数时抛出
     */
    private static int parseContentLength(String value) throws BadRequestException {
        if (value == null || value.isBlank()) {
            // 没有请求体时 Content-Length 可以不存在。
            return 0;
        }
        try {
            int length = Integer.parseInt(value);
            if (length < 0) {
                throw new BadRequestException("Content-Length must not be negative");
            }
            return length;
        } catch (NumberFormatException ex) {
            throw new BadRequestException("Invalid Content-Length: " + value);
        }
    }

    /**
     * 按 Content-Length 读取请求体。
     *
     * @param input Socket 输入流
     * @param contentLength 要读取的字节数
     * @return 请求体字节数组
     * @throws IOException 流提前结束或读取失败时抛出
     */
    private static byte[] readBody(InputStream input, int contentLength) throws IOException {
        byte[] body = new byte[contentLength];
        int offset = 0;
        while (offset < contentLength) {
            // InputStream.read 不保证一次读满，所以要循环直到读够 Content-Length。
            int read = input.read(body, offset, contentLength - offset);
            if (read < 0) {
                throw new EOFException("Unexpected end of stream while reading request body");
            }
            offset += read;
        }
        return body;
    }

    /**
     * 解析 query string 或 form body 中的参数。
     *
     * @param encoded 形如 {@code a=1&b=2} 的编码字符串
     * @param request 要写入参数的请求对象
     * @throws BadRequestException 参数 URL 编码不合法时抛出
     */
    private static void readParameters(String encoded, HttpRequest request) throws BadRequestException {
        if (encoded == null || encoded.isBlank()) {
            return;
        }

        // 参数格式：a=1&b=2。没有等号时把值视为空字符串。
        String[] pairs = encoded.split("&");
        for (String pair : pairs) {
            if (pair.isBlank()) {
                continue;
            }
            int separator = pair.indexOf('=');
            String name = separator >= 0 ? pair.substring(0, separator) : pair;
            String value = separator >= 0 ? pair.substring(separator + 1) : "";
            request.addParameter(decode(name), decode(value));
        }
    }

    /**
     * 解码 URL 编码字符串。
     *
     * @param value 原始编码字符串
     * @return UTF-8 解码后的字符串
     * @throws BadRequestException 编码格式不合法时抛出
     */
    private static String decode(String value) throws BadRequestException {
        try {
            // URLDecoder 会把 + 解码为空格，符合 form/query 参数的常见规则。
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid URL encoding: " + value);
        }
    }

    /**
     * 从输入流读取一行 HTTP 文本。
     *
     * <p>返回值不包含行尾的 CRLF 或 LF。这个方法是请求行和 Header 解析的基础。</p>
     *
     * @param input Socket 输入流
     * @return 一行文本；如果流已经结束且没有读到任何字节则返回 {@code null}
     * @throws IOException 读取失败或单行超过限制时抛出
     */
    private static String readLine(InputStream input) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        while (true) {
            int current = input.read();
            if (current < 0) {
                if (buffer.size() == 0) {
                    return null;
                }
                return buffer.toString(StandardCharsets.UTF_8);
            }
            if (current == '\n') {
                // HTTP 行以 CRLF 结尾，这里兼容只用 LF 的情况。
                byte[] bytes = buffer.toByteArray();
                int length = bytes.length;
                if (length > 0 && bytes[length - 1] == '\r') {
                    length--;
                }
                return new String(bytes, 0, length, StandardCharsets.UTF_8);
            }
            buffer.write(current);
            if (buffer.size() > MAX_LINE_LENGTH) {
                throw new BadRequestException("HTTP line is too long");
            }
        }
    }
}
