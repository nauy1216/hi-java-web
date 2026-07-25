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
    // 保存连接 Redis 的 TCP Socket。
    private final Socket socket;
    // Redis 响应从输入流读取。
    private final InputStream input;
    // Redis 命令写入输出流。
    private final OutputStream output;

    /**
     * 创建 Redis 客户端并连接服务器。
     *
     * @throws IOException Redis 连接失败时抛出
     */
    public RedisClient() throws IOException {
        // 创建未连接的 Socket。
        this.socket = new Socket();
        // 连接 Redis 主机和端口，并设置连接超时。
        this.socket.connect(new InetSocketAddress(RedisConfig.getHost(), RedisConfig.getPort()),
                RedisConfig.getTimeoutMillis());
        // 设置读取超时，避免 Redis 不响应时一直阻塞。
        this.socket.setSoTimeout(RedisConfig.getTimeoutMillis());
        // 获取 Socket 输入流。
        this.input = socket.getInputStream();
        // 获取 Socket 输出流。
        this.output = socket.getOutputStream();
        // 如果配置了密码，先执行 AUTH。
        authenticateIfNecessary();
    }

    /**
     * 执行 Redis GET 命令。
     *
     * @param key Redis key
     * @return key 对应的字符串值；key 不存在时返回 {@code null}
     */
    public String get(String key) throws IOException {
        // 按 Redis RESP 协议写入 GET key 命令。
        writeCommand("GET", key);
        // 读取 Redis 返回值。
        Object reply = readReply();
        // Redis bulk string 的 $-1 表示 key 不存在。
        if (reply == null) {
            // 返回 null 表示没有这个 key。
            return null;
        }
        // GET 返回字符串值。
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
        // 按 Redis RESP 协议写入 SET key value 命令。
        writeCommand("SET", key, value);
        // 读取 Redis 返回值。
        Object reply = readReply();
        // SET 成功时通常返回 OK。
        return String.valueOf(reply);
    }

    /**
     * 关闭 Redis 连接。
     */
    @Override
    public void close() throws IOException {
        // 关闭 Socket 会同时关闭对应输入流和输出流。
        socket.close();
    }

    /**
     * 如果配置了密码，则先发送 AUTH 命令。
     */
    private void authenticateIfNecessary() throws IOException {
        // 从配置读取 Redis 密码。
        String password = RedisConfig.getPassword();
        // 没有密码时不需要认证。
        if (password == null || password.isBlank()) {
            // 直接返回。
            return;
        }
        // 发送 AUTH password 命令。
        writeCommand("AUTH", password);
        // 读取 AUTH 响应，失败会在 readReply 中抛异常。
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
        // RESP 数组以 *数量 开头。
        writeAscii("*" + parts.length + "\r\n");
        // 每个命令片段都按 bulk string 写入。
        for (String part : parts) {
            // Redis 命令内容按 UTF-8 编码成字节。
            byte[] bytes = part.getBytes(StandardCharsets.UTF_8);
            // bulk string 先写 $字节长度。
            writeAscii("$" + bytes.length + "\r\n");
            // 再写实际字节内容。
            output.write(bytes);
            // 每个 bulk string 以 CRLF 结尾。
            writeAscii("\r\n");
        }
        // 刷新输出流，确保命令发给 Redis。
        output.flush();
    }

    /**
     * 读取一个 Redis 响应。
     *
     * @return Redis 响应值；空 bulk string 返回 {@code null}
     */
    private Object readReply() throws IOException {
        // RESP 响应第一个字节表示响应类型。
        int type = input.read();
        // 读到 -1 表示 Redis 连接已经关闭。
        if (type < 0) {
            // 抛出 EOFException 表示响应不完整。
            throw new EOFException("Redis connection closed");
        }
        // 根据 RESP 类型分派读取逻辑。
        return switch (type) {
            // + 表示简单字符串，例如 +OK。
            case '+' -> readSimpleString();
            // - 表示错误响应。
            case '-' -> throw new IOException("Redis error: " + readLine());
            // : 表示整数响应。
            case ':' -> Long.parseLong(readLine());
            // $ 表示 bulk string，GET 常见返回类型。
            case '$' -> readBulkString();
            // 其他 RESP 类型当前教学版暂不支持。
            default -> throw new IOException("Unsupported Redis reply type: " + (char) type);
        };
    }

    /**
     * 读取简单字符串响应。
     *
     * @return Redis 简单字符串，例如 OK
     */
    private String readSimpleString() throws IOException {
        // 简单字符串就是读取一行文本。
        return readLine();
    }

    /**
     * 读取 bulk string 响应。
     *
     * @return 字符串内容；Redis 返回 {@code $-1} 时表示 null
     */
    private String readBulkString() throws IOException {
        // bulk string 第一行是字节长度。
        int length = Integer.parseInt(readLine());
        // Redis 用 -1 表示 null bulk string。
        if (length < 0) {
            // 返回 null 表示 key 不存在。
            return null;
        }

        // 按长度读取 bulk string 内容。
        byte[] bytes = input.readNBytes(length);
        // 如果读到的字节数不够，说明响应提前结束。
        if (bytes.length != length) {
            // 抛出 EOFException。
            throw new EOFException("Unexpected end of Redis bulk string");
        }

        // bulk string 内容后面必须跟 CRLF。
        int cr = input.read();
        // 读取 LF。
        int lf = input.read();
        // 校验 CRLF。
        if (cr != '\r' || lf != '\n') {
            // 行尾不合法表示 Redis 响应格式错误。
            throw new IOException("Invalid Redis bulk string line ending");
        }
        // 把 bulk string 内容按 UTF-8 转成 Java 字符串。
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * 读取一行 RESP 文本，不包含 CRLF。
     *
     * @return 一行文本
     */
    private String readLine() throws IOException {
        // 暂存当前行字节。
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        // 一直读取到 LF。
        while (true) {
            // 每次读取一个字节。
            int current = input.read();
            // -1 表示 Redis 响应提前结束。
            if (current < 0) {
                // 抛出 EOFException。
                throw new EOFException("Unexpected end of Redis response");
            }
            // LF 表示当前行结束。
            if (current == '\n') {
                // 取出当前行字节。
                byte[] bytes = buffer.toByteArray();
                // 初始长度为缓冲区长度。
                int length = bytes.length;
                // Redis 行以 CRLF 结尾，所以需要去掉 CR。
                if (length > 0 && bytes[length - 1] == '\r') {
                    // 忽略 CR。
                    length--;
                }
                // 返回不包含 CRLF 的文本。
                return new String(bytes, 0, length, StandardCharsets.UTF_8);
            }
            // 普通字节加入当前行缓冲区。
            buffer.write(current);
        }
    }

    /**
     * 写入 ASCII 文本。
     *
     * @param value 要写入的文本
     */
    private void writeAscii(String value) throws IOException {
        // RESP 协议元信息只包含 ASCII 字符。
        output.write(value.getBytes(StandardCharsets.US_ASCII));
    }
}
