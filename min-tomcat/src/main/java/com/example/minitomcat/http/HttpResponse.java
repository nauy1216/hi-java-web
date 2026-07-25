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
    // reason 是状态码后面的原因短语，例如 OK 或 Not Found。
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
        // 保存状态码。
        this.status = status;
        // 根据状态码自动填充原因短语。
        this.reason = defaultReason(status);
    }

    /**
     * 设置响应状态码和自定义原因短语。
     *
     * @param status HTTP 状态码
     * @param reason 原因短语，例如 OK、Not Found
     */
    public void setStatus(int status, String reason) {
        // 保存调用方指定的状态码。
        this.status = status;
        // 保存调用方指定的原因短语。
        this.reason = reason;
    }

    /**
     * 设置一个响应头。
     *
     * @param name Header 名称
     * @param value Header 值
     */
    public void setHeader(String name, String value) {
        // 提交响应后不允许再改 Header。
        ensureNotCommitted();
        // 写入或覆盖指定响应头。
        headers.put(name, value);
    }

    /**
     * 设置响应内容类型。
     *
     * @param contentType Content-Type 值，例如 {@code text/plain; charset=utf-8}
     */
    public void setContentType(String contentType) {
        // Content-Type 本质上就是一个响应头。
        setHeader("Content-Type", contentType);
    }

    /**
     * 获取响应体字节流。
     *
     * @return 可写入响应体的输出流
     */
    public OutputStream getBodyStream() {
        // 提交响应后不允许再写 Body。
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
        // 提交响应后不允许再写 Body。
        ensureNotCommitted();
        // 把字符串按 UTF-8 转成字节后写入内存 Body。
        body.write(text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 构造一个错误响应。
     *
     * @param status HTTP 错误状态码
     * @param message 响应体中的错误说明
     */
    public void sendError(int status, String message) throws IOException {
        // 提交响应后不能再改成错误响应。
        ensureNotCommitted();
        // 设置错误状态码。
        this.status = status;
        // 使用内置原因短语。
        this.reason = defaultReason(status);

        // 错误响应会重置之前写入的 Header 和 Body，避免混入业务响应。
        headers.clear();
        // 清空之前写入的响应体。
        body.reset();
        // 错误响应默认使用纯文本。
        setContentType("text/plain; charset=utf-8");
        // 写入错误说明。
        write(message);
        // 末尾加换行，curl 或终端查看时更清楚。
        write(System.lineSeparator());
    }

    /**
     * 把响应对象序列化为 HTTP 报文，并写入 Socket 输出流。
     *
     * @param output Socket 输出流
     */
    public void commit(OutputStream output) throws IOException {
        // 防止同一个响应被重复提交。
        ensureNotCommitted();

        // HTTP Date 头使用 GMT/UTC，这是 HTTP 规范中的常见格式。
        headers.putIfAbsent("Date", DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(ZoneOffset.UTC)));
        // Server 头用于标识服务器名称。
        headers.putIfAbsent("Server", "MinTomcat/1.0");
        // 如果业务代码没设置 Content-Type，就使用默认纯文本。
        headers.putIfAbsent("Content-Type", "text/plain; charset=utf-8");

        // 因为不实现 chunked，所以必须明确 Content-Length。
        headers.put("Content-Length", String.valueOf(body.size()));

        // 本项目一个连接只处理一个请求，因此主动关闭连接。
        headers.putIfAbsent("Connection", "close");

        // 响应行，例如：HTTP/1.1 200 OK
        writeAscii(output, "HTTP/1.1 " + status + " " + reason + "\r\n");

        // 响应头，每行一个 Header。
        for (Map.Entry<String, String> header : headers.entrySet()) {
            // 按 Header-Name: value 格式写入响应头。
            writeAscii(output, header.getKey() + ": " + header.getValue() + "\r\n");
        }

        // 空行分隔 Header 和 Body。
        writeAscii(output, "\r\n");
        // 把内存中的响应体写入 Socket 输出流。
        body.writeTo(output);
        // 刷新输出流，确保数据发送给客户端。
        output.flush();
        // 标记响应已提交。
        committed = true;
    }

    /**
     * 检查响应是否已经提交。
     *
     * <p>HTTP 响应一旦写回客户端，就不能再安全修改 Header 或 Body。</p>
     */
    private void ensureNotCommitted() {
        // committed 为 true 表示响应报文已经写入客户端。
        if (committed) {
            // 已提交响应不能再修改，否则客户端看到的状态会不一致。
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
            // 请求成功。
            case 200 -> "OK";
            // 资源创建成功。
            case 201 -> "Created";
            // 请求成功但没有响应体。
            case 204 -> "No Content";
            // 客户端请求格式错误。
            case 400 -> "Bad Request";
            // 请求路径找不到。
            case 404 -> "Not Found";
            // 请求方法不支持。
            case 405 -> "Method Not Allowed";
            // 服务器内部错误。
            case 500 -> "Internal Server Error";
            // 其他状态码返回通用描述。
            default -> "HTTP Status " + status;
        };
    }
}
