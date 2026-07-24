package com.example.tomcatexample.db;

/**
 * 数据库连接配置。
 *
 * <p>这个项目模拟最原生的 Tomcat Web 应用开发体验，所以不引入连接池，
 * 每次查询都通过 JDBC DriverManager 获取连接。</p>
 *
 * <p>默认连接前面 Docker 中准备好的 MySQL 5.6：</p>
 *
 * <ul>
 *   <li>数据库：example</li>
 *   <li>用户名：root</li>
 *   <li>密码：123456</li>
 *   <li>地址：127.0.0.1:3306</li>
 * </ul>
 *
 * <p>如果你的本机配置不同，可以通过环境变量覆盖。</p>
 */
public final class DatabaseConfig {
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/example?useUnicode=true&characterEncoding=utf8&useSSL=false";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "123456";

    /**
     * 工具类不需要实例化。
     */
    private DatabaseConfig() {
    }

    /**
     * 获取 JDBC URL。
     *
     * @return JDBC URL
     */
    public static String getUrl() {
        return readEnv("TOMCAT_EXAMPLE_DB_URL", DEFAULT_URL);
    }

    /**
     * 获取数据库用户名。
     *
     * @return 数据库用户名
     */
    public static String getUser() {
        return readEnv("TOMCAT_EXAMPLE_DB_USER", DEFAULT_USER);
    }

    /**
     * 获取数据库密码。
     *
     * @return 数据库密码
     */
    public static String getPassword() {
        return readEnv("TOMCAT_EXAMPLE_DB_PASSWORD", DEFAULT_PASSWORD);
    }

    /**
     * 读取环境变量，环境变量不存在或为空时使用默认值。
     *
     * @param name 环境变量名
     * @param defaultValue 默认值
     * @return 配置值
     */
    private static String readEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}
