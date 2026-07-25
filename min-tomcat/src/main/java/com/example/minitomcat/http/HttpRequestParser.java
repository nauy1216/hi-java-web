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
        // 空连接或者空请求行直接返回 null。
        if (requestLine == null || requestLine.isBlank()) {
            // 让 Processor 知道无需响应。
            return null;
        }

        // 请求行必须被空格分成三段：method、request-target、protocol。
        String[] requestParts = requestLine.split(" ", 3);
        // HTTP 请求行格式不符合三段结构时认为是坏请求。
        if (requestParts.length != 3) {
            // 抛出 400 对应异常。
            throw new BadRequestException("Invalid request line: " + requestLine);
        }

        // 第一段是 HTTP 方法，统一转成大写。
        String method = requestParts[0].toUpperCase(Locale.ROOT);
        // 第二段是请求目标，可能包含 query string。
        String requestTarget = requestParts[1];
        // 第三段是协议版本。
        String protocol = requestParts[2];
        // 教学版只支持 GET 和 POST。
        if (!"GET".equals(method) && !"POST".equals(method)) {
            // 其他方法统一返回 400，提示能力范围。
            throw new BadRequestException("Only GET and POST are supported");
        }

        // Header 紧跟在请求行后，直到空行为止。
        Map<String, String> headers = readHeaders(input);

        // Body 长度由 Content-Length 决定。本项目不实现 chunked 传输。
        int contentLength = parseContentLength(headers.get("content-length"));
        // 按 Content-Length 读取固定长度请求体。
        byte[] body = readBody(input, contentLength);

        // request-target 可能是 /path，也可能是 /path?name=value。
        String rawPath = requestTarget;
        // 默认没有 query string。
        String queryString = "";
        // 查找问号位置。
        int queryStart = requestTarget.indexOf('?');
        // 如果包含问号，就把路径和 query 拆开。
        if (queryStart >= 0) {
            // 问号前面是原始路径。
            rawPath = requestTarget.substring(0, queryStart);
            // 问号后面是原始 query string。
            queryString = requestTarget.substring(queryStart + 1);
        }

        // URL 中可能包含 %E4%B8%AD%E6%96%87 这类编码，需要解码成正常字符串。
        String path = decode(rawPath.isBlank() ? "/" : rawPath);
        // 创建请求对象，保存解析出的基础信息。
        HttpRequest request = new HttpRequest(method, requestTarget, path, queryString, protocol, headers, body);

        // 解析 GET query 参数。
        readParameters(queryString, request);

        // 读取 Content-Type，用于判断 POST body 是否是表单格式。
        String contentType = headers.getOrDefault("content-type", "");
        // application/x-www-form-urlencoded 是 HTML 表单最常见的提交格式。
        if ("POST".equals(method) && contentType.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded")) {
            // 解析 HTML 表单最常见的 POST 格式：name=codex&lang=java。
            readParameters(new String(body, StandardCharsets.UTF_8), request);
        }

        // 返回完整请求对象。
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
        // 使用有序 Map 保存 Header，方便调试时按原顺序查看。
        Map<String, String> headers = new LinkedHashMap<>();
        // 保存当前读取到的一行 Header。
        String line;
        // 一直读到空行，空行表示 Header 区域结束。
        while ((line = readLine(input)) != null && !line.isEmpty()) {
            // Header 格式：Name: value。
            int separator = line.indexOf(':');
            // 冒号必须存在，并且 Header 名不能是空字符串。
            if (separator <= 0) {
                // Header 格式错误，返回 400。
                throw new BadRequestException("Invalid header line: " + line);
            }

            // Header 名统一小写，方便后续查询 content-length/content-type。
            String name = line.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            // 冒号后面的内容去掉前后空白作为 Header 值。
            String value = line.substring(separator + 1).trim();
            // 保存 Header。
            headers.put(name, value);
        }
        // 返回解析完成的 Header Map。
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
        // 没有 Content-Length 时认为没有请求体。
        if (value == null || value.isBlank()) {
            // 没有请求体时 Content-Length 可以不存在。
            return 0;
        }
        // Content-Length 必须是整数。
        try {
            // 把 Header 值解析成 int。
            int length = Integer.parseInt(value);
            // 请求体长度不能是负数。
            if (length < 0) {
                // 负数长度是非法请求。
                throw new BadRequestException("Content-Length must not be negative");
            }
            // 返回合法长度。
            return length;
        } catch (NumberFormatException ex) {
            // 无法解析成数字时返回 400。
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
        // 按 Content-Length 创建固定大小字节数组。
        byte[] body = new byte[contentLength];
        // offset 表示已经读取了多少字节。
        int offset = 0;
        // 循环读取直到读满 Content-Length。
        while (offset < contentLength) {
            // InputStream.read 不保证一次读满，所以要循环直到读够 Content-Length。
            int read = input.read(body, offset, contentLength - offset);
            // read < 0 表示流提前结束。
            if (read < 0) {
                // 请求体不完整时抛出 EOFException。
                throw new EOFException("Unexpected end of stream while reading request body");
            }
            // 累加本次读取的字节数。
            offset += read;
        }
        // 返回完整请求体。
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
        // 空参数字符串不需要解析。
        if (encoded == null || encoded.isBlank()) {
            // 直接返回。
            return;
        }

        // 参数格式：a=1&b=2。没有等号时把值视为空字符串。
        String[] pairs = encoded.split("&");
        // 遍历每一个 name=value 参数对。
        for (String pair : pairs) {
            // 跳过空参数片段。
            if (pair.isBlank()) {
                // 继续下一个片段。
                continue;
            }
            // 查找等号位置。
            int separator = pair.indexOf('=');
            // 等号前面是参数名；没有等号时整个片段作为参数名。
            String name = separator >= 0 ? pair.substring(0, separator) : pair;
            // 等号后面是参数值；没有等号时值为空字符串。
            String value = separator >= 0 ? pair.substring(separator + 1) : "";
            // URL 解码后加入请求参数表。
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
        // URLDecoder 可能因为非法百分号编码抛 IllegalArgumentException。
        try {
            // URLDecoder 会把 + 解码为空格，符合 form/query 参数的常见规则。
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            // 编码非法时抛出 400 对应异常。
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
        // 用字节数组暂存当前行内容。
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        // 持续读取直到遇到换行或流结束。
        while (true) {
            // 每次从输入流读取一个字节。
            int current = input.read();
            // current < 0 表示流已经结束。
            if (current < 0) {
                // 如果没有读到任何内容，返回 null 表示没有请求。
                if (buffer.size() == 0) {
                    // 没有任何字节。
                    return null;
                }
                // 已经读到部分内容但没有换行，也按一行返回。
                return buffer.toString(StandardCharsets.UTF_8);
            }
            // 遇到 LF 表示当前行结束。
            if (current == '\n') {
                // HTTP 行以 CRLF 结尾，这里兼容只用 LF 的情况。
                byte[] bytes = buffer.toByteArray();
                // length 先等于缓冲区总长度。
                int length = bytes.length;
                // 如果 LF 前一个字节是 CR，就去掉 CR。
                if (length > 0 && bytes[length - 1] == '\r') {
                    // 忽略 CR 字符。
                    length--;
                }
                // 把当前行字节转成 UTF-8 字符串。
                return new String(bytes, 0, length, StandardCharsets.UTF_8);
            }
            // 普通字节写入当前行缓冲区。
            buffer.write(current);
            // 单行超过上限时拒绝请求。
            if (buffer.size() > MAX_LINE_LENGTH) {
                // 抛出 400 对应异常。
                throw new BadRequestException("HTTP line is too long");
            }
        }
    }
}
