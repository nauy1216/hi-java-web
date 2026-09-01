package com.example.mybatisplusexample.config;

/**
 * MyBatis-Plus 示例的数据库配置。
 */
public final class DatabaseConfig {
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/library_system?useUnicode=true&characterEncoding=utf8&useSSL=false";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "123456";

    private DatabaseConfig() {
    }

    public static String getUrl() {
        return readEnv("MYBATIS_PLUS_EXAMPLE_DB_URL", DEFAULT_URL);
    }

    public static String getUser() {
        return readEnv("MYBATIS_PLUS_EXAMPLE_DB_USER", DEFAULT_USER);
    }

    public static String getPassword() {
        return readEnv("MYBATIS_PLUS_EXAMPLE_DB_PASSWORD", DEFAULT_PASSWORD);
    }

    private static String readEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
