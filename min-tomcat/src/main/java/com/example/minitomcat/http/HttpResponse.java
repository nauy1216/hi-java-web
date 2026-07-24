package com.example.minitomcat.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * HTTP 响应对象。
 *
 * <p>Servlet 不直接操作 Socket，而是把状态码、Header 和 Body 写到这个对象里。
 * 最后由 Processor 调用 commit，把它序列化成标准 HTTP 响应报文。</p>
 */
public final class HttpResponse {
    // 默认响应是 200 OK。
    private int status = 200;
    private String reason = "OK";

    // LinkedHashMap 保持 Header 写入顺序，调试时更容易阅读。
    private final Map<String, String> headers = new LinkedHashMap<>();

    // 先把 Body 写入内存，commit 时才能计算 Content-Length。
    private final ByteArrayOutputStream body = new ByteArrayOutputStream();

    // 一旦写回 Socket，响应就不能再修改。
    private boolean committed;

    /**
     * 设置响应状态码，并使用内置原因短语。
     *
     * @param status HTTP 状态码
     */
    public void setStatus(int status) {
        this.status = status;
        this.reason = defaultReason(status);
    }

    /**
     * 设置响应状态码和自定义原因短语。
     *
     * @param status HTTP 状态码
     * @param reason 原因短语，例如 OK、Not Found
     */
    public void setStatus(int status, String reason) {
        this.status = status;
        this.reason = reason;
    }

    /**
     * 设置一个响应头。
     *
     * @param name Header 名称
     * @param value Header 值
     */
    public void setHeader(String name, String value) {
        ensureNotCommitted();
        headers.put(name, value);
    }

    /**
     * 设置响应内容类型。
     *
     * @param contentType Content-Type 值，例如 {@code text/plain; charset=utf-8}
     */
    public void setContentType(String contentType) {
        setHeader("Content-Type", contentType);
    }

    /**
     * 获取响应体字节流。
     *
     * @return 可写入响应体的输出流
     */
    public OutputStream getBodyStream() {
        ensureNotCommitted();
        // 提供字节流接口，方便未来写二进制内容。
        return body;
    }

    /**
     * 写入一段 UTF-8 文本到响应体。
     *
     * @param text 要写入的文本
     */
    public void write(String text) throws IOException {
        ensureNotCommitted();
        body.write(text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 构造一个错误响应。
     *
     * @param status HTTP 错误状态码
     * @param message 响应体中的错误说明
     */
    public void sendError(int status, String message) throws IOException {
        ensureNotCommitted();
        this.status = status;
        this.reason = defaultReason(status);

        // 错误响应会重置之前写入的 Header 和 Body，避免混入业务响应。
        headers.clear();
        body.reset();
        setContentType("text/plain; charset=utf-8");
        write(message);
        write(System.lineSeparator());
    }

    /**
     * 把响应对象序列化为 HTTP 报文，并写入 Socket 输出流。
     *
     * @param output Socket 输出流
     */
    public void commit(OutputStream output) throws IOException {
        ensureNotCommitted();

        // HTTP Date 头使用 GMT/UTC，这是 HTTP 规范中的常见格式。
        headers.putIfAbsent("Date", DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(ZoneOffset.UTC)));
        headers.putIfAbsent("Server", "MinTomcat/1.0");
        headers.putIfAbsent("Content-Type", "text/plain; charset=utf-8");

        // 因为不实现 chunked，所以必须明确 Content-Length。
        headers.put("Content-Length", String.valueOf(body.size()));

        // 本项目一个连接只处理一个请求，因此主动关闭连接。
        headers.putIfAbsent("Connection", "close");

        // 响应行，例如：HTTP/1.1 200 OK
        writeAscii(output, "HTTP/1.1 " + status + " " + reason + "\r\n");

        // 响应头，每行一个 Header。
        for (Map.Entry<String, String> header : headers.entrySet()) {
            writeAscii(output, header.getKey() + ": " + header.getValue() + "\r\n");
        }

        // 空行分隔 Header 和 Body。
        writeAscii(output, "\r\n");
        body.writeTo(output);
        output.flush();
        committed = true;
    }

    /**
     * 检查响应是否已经提交。
     *
     * <p>HTTP 响应一旦写回客户端，就不能再安全修改 Header 或 Body。</p>
     */
    private void ensureNotCommitted() {
        if (committed) {
            throw new IllegalStateException("Response has already been committed");
        }
    }

    /**
     * 写入 HTTP 响应行或 Header。
     *
     * @param output 目标输出流
     * @param value 要写入的 ASCII 文本
     */
    private static void writeAscii(OutputStream output, String value) throws IOException {
        // HTTP 响应行和 Header 使用 ASCII 足够；Body 可单独用 UTF-8。
        output.write(value.getBytes(StandardCharsets.US_ASCII));
    }

    /**
     * 根据状态码返回默认原因短语。
     *
     * @param status HTTP 状态码
     * @return 原因短语
     */
    private static String defaultReason(int status) {
        // 覆盖学习项目常用状态码，其余状态码给一个通用原因短语。
        return switch (status) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 500 -> "Internal Server Error";
            default -> "HTTP Status " + status;
        };
    }
}
