package com.example.minitomcat.redis;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * 原生 Redis 客户端。
 *
 * <p>这里不使用 Jedis、Lettuce 等第三方包，而是直接用 JDK Socket 按 Redis RESP
 * 协议发送命令。这样能看清楚 Redis 客户端最底层到底在做什么。</p>
 */
public final class RedisClient implements Closeable {
    private final Socket socket;
    private final InputStream input;
    private final OutputStream output;

    /**
     * 创建 Redis 客户端并连接服务器。
     *
     * @throws IOException Redis 连接失败时抛出
     */
    public RedisClient() throws IOException {
        this.socket = new Socket();
        this.socket.connect(new InetSocketAddress(RedisConfig.getHost(), RedisConfig.getPort()),
                RedisConfig.getTimeoutMillis());
        this.socket.setSoTimeout(RedisConfig.getTimeoutMillis());
        this.input = socket.getInputStream();
        this.output = socket.getOutputStream();
        authenticateIfNecessary();
    }

    /**
     * 执行 Redis GET 命令。
     *
     * @param key Redis key
     * @return key 对应的字符串值；key 不存在时返回 {@code null}
     */
    public String get(String key) throws IOException {
        writeCommand("GET", key);
        Object reply = readReply();
        if (reply == null) {
            return null;
        }
        return String.valueOf(reply);
    }

    /**
     * 执行 Redis SET 命令。
     *
     * @param key Redis key
     * @param value Redis value
     * @return Redis 返回值，成功时通常是 OK
     */
    public String set(String key, String value) throws IOException {
        writeCommand("SET", key, value);
        Object reply = readReply();
        return String.valueOf(reply);
    }

    /**
     * 关闭 Redis 连接。
     */
    @Override
    public void close() throws IOException {
        socket.close();
    }

    /**
     * 如果配置了密码，则先发送 AUTH 命令。
     */
    private void authenticateIfNecessary() throws IOException {
        String password = RedisConfig.getPassword();
        if (password == null || password.isBlank()) {
            return;
        }
        writeCommand("AUTH", password);
        readReply();
    }

    /**
     * 按 RESP 数组格式写入 Redis 命令。
     *
     * <p>例如 {@code SET name codex} 会被编码为：</p>
     *
     * <pre>
     * *3\r\n
     * $3\r\n
     * SET\r\n
     * $4\r\n
     * name\r\n
     * $5\r\n
     * codex\r\n
     * </pre>
     *
     * @param parts 命令和参数
     */
    private void writeCommand(String... parts) throws IOException {
        writeAscii("*" + parts.length + "\r\n");
        for (String part : parts) {
            byte[] bytes = part.getBytes(StandardCharsets.UTF_8);
            writeAscii("$" + bytes.length + "\r\n");
            output.write(bytes);
            writeAscii("\r\n");
        }
        output.flush();
    }

    /**
     * 读取一个 Redis 响应。
     *
     * @return Redis 响应值；空 bulk string 返回 {@code null}
     */
    private Object readReply() throws IOException {
        int type = input.read();
        if (type < 0) {
            throw new EOFException("Redis connection closed");
        }
        return switch (type) {
            case '+' -> readSimpleString();
            case '-' -> throw new IOException("Redis error: " + readLine());
            case ':' -> Long.parseLong(readLine());
            case '$' -> readBulkString();
            default -> throw new IOException("Unsupported Redis reply type: " + (char) type);
        };
    }

    /**
     * 读取简单字符串响应。
     *
     * @return Redis 简单字符串，例如 OK
     */
    private String readSimpleString() throws IOException {
        return readLine();
    }

    /**
     * 读取 bulk string 响应。
     *
     * @return 字符串内容；Redis 返回 {@code $-1} 时表示 null
     */
    private String readBulkString() throws IOException {
        int length = Integer.parseInt(readLine());
        if (length < 0) {
            return null;
        }

        byte[] bytes = input.readNBytes(length);
        if (bytes.length != length) {
            throw new EOFException("Unexpected end of Redis bulk string");
        }

        int cr = input.read();
        int lf = input.read();
        if (cr != '\r' || lf != '\n') {
            throw new IOException("Invalid Redis bulk string line ending");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * 读取一行 RESP 文本，不包含 CRLF。
     *
     * @return 一行文本
     */
    private String readLine() throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        while (true) {
            int current = input.read();
            if (current < 0) {
                throw new EOFException("Unexpected end of Redis response");
            }
            if (current == '\n') {
                byte[] bytes = buffer.toByteArray();
                int length = bytes.length;
                if (length > 0 && bytes[length - 1] == '\r') {
                    length--;
                }
                return new String(bytes, 0, length, StandardCharsets.UTF_8);
            }
            buffer.write(current);
        }
    }

    /**
     * 写入 ASCII 文本。
     *
     * @param value 要写入的文本
     */
    private void writeAscii(String value) throws IOException {
        output.write(value.getBytes(StandardCharsets.US_ASCII));
    }
}
