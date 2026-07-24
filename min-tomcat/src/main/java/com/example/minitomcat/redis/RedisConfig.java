package com.example.minitomcat.redis;

/**
 * Redis 连接配置。
 *
 * <p>默认连接本机 Docker 中的 Redis 7.2：{@code 127.0.0.1:6379}。
 * 如果后续端口或密码变化，可以通过环境变量覆盖。</p>
 */
public final class RedisConfig {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 6379;
    private static final int DEFAULT_TIMEOUT_MILLIS = 3_000;

    /**
     * 配置类不需要创建实例。
     */
    private RedisConfig() {
    }

    /**
     * 获取 Redis 主机地址。
     *
     * @return Redis host
     */
    public static String getHost() {
        return readEnv("MIN_TOMCAT_REDIS_HOST", DEFAULT_HOST);
    }

    /**
     * 获取 Redis 端口。
     *
     * @return Redis port
     */
    public static int getPort() {
        return readIntEnv("MIN_TOMCAT_REDIS_PORT", DEFAULT_PORT);
    }

    /**
     * 获取 Redis 连接和读取超时时间。
     *
     * @return 超时时间，单位毫秒
     */
    public static int getTimeoutMillis() {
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
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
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
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }
}
