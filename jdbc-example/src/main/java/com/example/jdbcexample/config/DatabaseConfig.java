package com.example.jdbcexample.config;

/**
 * JDBC 示例项目的数据库配置。
 *
 * <p>为了让项目尽量简单，这里不引入配置框架，直接从环境变量读取配置。
 * 如果环境变量不存在，就使用本项目 Docker MySQL 的默认连接信息。</p>
 */
public final class DatabaseConfig {
    /**
     * 默认 JDBC URL，连接本机 MySQL 中的 library_system 数据库。
     */
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/library_system?useUnicode=true&characterEncoding=utf8&useSSL=false";

    /**
     * 默认数据库用户名。
     */
    private static final String DEFAULT_USER = "root";

    /**
     * 默认数据库密码。
     */
    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 配置工具类不需要创建实例。
     */
    private DatabaseConfig() {
    }

    /**
     * 获取 JDBC URL。
     *
     * @return JDBC URL
     */
    public static String getUrl() {
        return readEnv("JDBC_EXAMPLE_DB_URL", DEFAULT_URL);
    }

    /**
     * 获取数据库用户名。
     *
     * @return 数据库用户名
     */
    public static String getUser() {
        return readEnv("JDBC_EXAMPLE_DB_USER", DEFAULT_USER);
    }

    /**
     * 获取数据库密码。
     *
     * @return 数据库密码
     */
    public static String getPassword() {
        return readEnv("JDBC_EXAMPLE_DB_PASSWORD", DEFAULT_PASSWORD);
    }

    /**
     * 读取环境变量。
     *
     * @param name 环境变量名称
     * @param defaultValue 默认值
     * @return 环境变量存在时返回环境变量，否则返回默认值
     */
    private static String readEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}
