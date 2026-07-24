package com.example.minitomcat.db;

/**
 * 数据库连接配置。
 *
 * <p>为了方便学习，默认连接本机 Docker 中的 MySQL 5.6：
 * {@code example} 数据库、{@code root/123456}。如果需要修改，可以通过环境变量覆盖。</p>
 */
public final class DatabaseConfig {
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/example?useUnicode=true&characterEncoding=utf8&useSSL=false";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 配置类不需要创建实例。
     */
    private DatabaseConfig() {
    }

    /**
     * 获取 JDBC URL。
     *
     * @return 数据库连接地址
     */
    public static String getUrl() {
        return readEnv("MIN_TOMCAT_DB_URL", DEFAULT_URL);
    }

    /**
     * 获取数据库用户名。
     *
     * @return 数据库用户名
     */
    public static String getUser() {
        return readEnv("MIN_TOMCAT_DB_USER", DEFAULT_USER);
    }

    /**
     * 获取数据库密码。
     *
     * @return 数据库密码
     */
    public static String getPassword() {
        return readEnv("MIN_TOMCAT_DB_PASSWORD", DEFAULT_PASSWORD);
    }

    /**
     * 读取环境变量，环境变量不存在或为空时使用默认值。
     *
     * @param name 环境变量名称
     * @param defaultValue 默认值
     * @return 最终配置值
     */
    private static String readEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}
