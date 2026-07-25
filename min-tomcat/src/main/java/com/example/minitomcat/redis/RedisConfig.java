package com.example.minitomcat.redis;

/**
 * Redis 连接配置。
 *
 * <p>默认连接本机 Docker 中的 Redis 7.2：{@code 127.0.0.1:6379}。
 * 如果后续端口或密码变化，可以通过环境变量覆盖。</p>
 */
public final class RedisConfig {
    // 默认 Redis 主机。
    private static final String DEFAULT_HOST = "127.0.0.1";
    // 默认 Redis 端口。
    private static final int DEFAULT_PORT = 6379;
    // 默认连接和读取超时时间。
    private static final int DEFAULT_TIMEOUT_MILLIS = 3_000;

    /**
     * 配置类不需要创建实例。
     */
    private RedisConfig() {
        // 私有构造器防止外部创建配置类实例。
    }

    /**
     * 获取 Redis 主机地址。
     *
     * @return Redis host
     */
    public static String getHost() {
        // 优先读取环境变量 MIN_TOMCAT_REDIS_HOST。
        return readEnv("MIN_TOMCAT_REDIS_HOST", DEFAULT_HOST);
    }

    /**
     * 获取 Redis 端口。
     *
     * @return Redis port
     */
    public static int getPort() {
        // 优先读取环境变量 MIN_TOMCAT_REDIS_PORT。
        return readIntEnv("MIN_TOMCAT_REDIS_PORT", DEFAULT_PORT);
    }

    /**
     * 获取 Redis 连接和读取超时时间。
     *
     * @return 超时时间，单位毫秒
     */
    public static int getTimeoutMillis() {
        // 优先读取环境变量 MIN_TOMCAT_REDIS_TIMEOUT_MILLIS。
        return readIntEnv("MIN_TOMCAT_REDIS_TIMEOUT_MILLIS", DEFAULT_TIMEOUT_MILLIS);
    }

    /**
     * 获取 Redis 密码。
     *
     * <p>当前 docker/redis72 默认没有设置密码，所以默认返回空字符串。</p>
     *
     * @return Redis 密码；没有密码时为空字符串
     */
    public static String getPassword() {
        // 优先读取环境变量 MIN_TOMCAT_REDIS_PASSWORD。
        return readEnv("MIN_TOMCAT_REDIS_PASSWORD", "");
    }

    /**
     * 读取字符串环境变量。
     *
     * @param name 环境变量名称
     * @param defaultValue 默认值
     * @return 环境变量值或默认值
     */
    private static String readEnv(String name, String defaultValue) {
        // 从操作系统环境变量读取字符串。
        String value = System.getenv(name);
        // 环境变量不存在或空白时使用默认值。
        if (value == null || value.isBlank()) {
            // 返回默认值。
            return defaultValue;
        }
        // 返回环境变量值。
        return value;
    }

    /**
     * 读取整数环境变量。
     *
     * @param name 环境变量名称
     * @param defaultValue 默认值
     * @return 环境变量整数值或默认值
     */
    private static int readIntEnv(String name, int defaultValue) {
        // 从操作系统环境变量读取字符串。
        String value = System.getenv(name);
        // 环境变量不存在或空白时使用默认值。
        if (value == null || value.isBlank()) {
            // 返回默认整数值。
            return defaultValue;
        }
        // 把环境变量值转换成整数。
        return Integer.parseInt(value);
    }
}
