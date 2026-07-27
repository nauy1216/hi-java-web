package com.example.jdbcexample.jdbc;

import com.example.jdbcexample.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;

/**
 * JDBC 连接工厂。
 *
 * <p>这里故意不使用连接池，让你能直接看到 JDBC 最原始的入口：
 * {@link DriverManager#getConnection(String, String, String)}。</p>
 *
 * <p>真实项目里通常会使用连接池，例如 HikariCP。学习 JDBC 时先从这个类开始，
 * 能更容易理解连接、自动提交、只读连接、事务边界这些基础概念。</p>
 */
public final class JdbcConnectionFactory {
    /**
     * 工具类不需要创建实例。
     */
    private JdbcConnectionFactory() {
    }

    /**
     * 创建一个新的数据库连接。
     *
     * <p>调用方使用完成后必须关闭连接，推荐使用 try-with-resources。</p>
     *
     * @return JDBC 连接
     * @throws SQLException 连接失败时抛出
     */
    public static Connection getConnection() throws SQLException {
        return createRawConnection();
    }

    /**
     * 创建一个只读连接。
     *
     * <p>只读连接适合查询场景。它会调用 {@link Connection#setReadOnly(boolean)}，
     * 告诉数据库和驱动：这条连接理论上只做查询，不应该执行新增、修改、删除。</p>
     *
     * <p>注意：不同数据库对只读连接的强制程度不完全一样。学习时可以把它理解成
     * 一种“明确表达意图”的写法，而不是所有数据库都会百分百拦截写操作。</p>
     *
     * @return 只读 JDBC 连接
     * @throws SQLException 连接失败或设置只读失败时抛出
     */
    public static Connection getReadOnlyConnection() throws SQLException {
        Connection connection = createRawConnection();
        connection.setReadOnly(true);
        return connection;
    }

    /**
     * 创建一个需要手动提交事务的连接。
     *
     * <p>JDBC 默认通常是 autoCommit=true，也就是每条 SQL 执行完自动提交。
     * 调用这个方法后，连接的 autoCommit=false，需要调用方自己 commit 或 rollback。</p>
     *
     * @return 手动提交事务的 JDBC 连接
     * @throws SQLException 连接失败或设置自动提交失败时抛出
     */
    public static Connection getManualCommitConnection() throws SQLException {
        Connection connection = createRawConnection();
        connection.setAutoCommit(false);
        return connection;
    }

    /**
     * 测试数据库是否可以连接。
     *
     * <p>这个方法适合启动前检查或测试前检查。它只负责确认连接能打开，
     * 不会执行具体业务 SQL。</p>
     *
     * @return 数据库可连接返回 true，否则返回 false
     */
    public static boolean canConnect() {
        try (Connection ignored = getConnection()) {
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * 获取当前数据库连接信息。
     *
     * <p>这个方法不会返回密码，适合在日志或 README 示例中打印当前连接目标。</p>
     *
     * @return 当前 JDBC URL 和用户名
     */
    public static String describeConnection() {
        return "url=" + DatabaseConfig.getUrl() + ", user=" + DatabaseConfig.getUser();
    }

    /**
     * 使用普通连接执行一段 JDBC 代码，并自动关闭连接。
     *
     * <p>DAO 中经常会出现“获取连接、执行代码、关闭连接”的重复结构。
     * 这个方法把这部分固定流程收起来，调用方只需要关心拿到连接后做什么。</p>
     *
     * @param callback 拿到连接后要执行的代码
     * @param <T> 返回值类型
     * @return callback 的返回值
     * @throws SQLException 数据库操作失败时抛出
     */
    public static <T> T executeWithConnection(ConnectionCallback<T> callback) throws SQLException {
        try (Connection connection = getConnection()) {
            return callback.doWithConnection(connection);
        }
    }

    /**
     * 使用只读连接执行查询代码，并自动关闭连接。
     *
     * <p>这个方法适合只查询不修改的场景。执行结束前会尽量恢复 readOnly 状态，
     * 方便以后替换成连接池时减少状态污染。</p>
     *
     * @param callback 拿到只读连接后要执行的代码
     * @param <T> 返回值类型
     * @return callback 的返回值
     * @throws SQLException 数据库操作失败时抛出
     */
    public static <T> T executeReadOnly(ConnectionCallback<T> callback) throws SQLException {
        try (Connection connection = getReadOnlyConnection()) {
            try {
                return callback.doWithConnection(connection);
            } finally {
                resetReadOnlyQuietly(connection);
            }
        }
    }

    /**
     * 在事务中执行一段 JDBC 代码。
     *
     * <p>这个方法演示事务模板的思想：
     * 成功时统一 commit，失败时统一 rollback，最后恢复 autoCommit。</p>
     *
     * @param callback 事务内要执行的代码
     * @param <T> 返回值类型
     * @return callback 的返回值
     * @throws SQLException 数据库操作失败时抛出
     */
    public static <T> T executeInTransaction(ConnectionCallback<T> callback) throws SQLException {
        try (Connection connection = getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            JdbcSqlLogger.transaction("BEGIN executeInTransaction");
            try {
                T result = callback.doWithConnection(connection);
                connection.commit();
                JdbcSqlLogger.transaction("COMMIT executeInTransaction");
                return result;
            } catch (SQLException | RuntimeException ex) {
                rollbackQuietly(connection);
                JdbcSqlLogger.transaction("ROLLBACK executeInTransaction");
                throw ex;
            } finally {
                connection.setAutoCommit(oldAutoCommit);
            }
        }
    }

    /**
     * 安静关闭连接。
     *
     * <p>如果你使用 try-with-resources，一般不需要这个方法。
     * 它主要用于演示早期 JDBC 代码里常见的 finally 关闭资源写法。</p>
     *
     * @param connection 要关闭的连接，可以为 null
     */
    public static void closeQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
            // 关闭失败通常不应该覆盖前面真正的业务异常，所以这里安静忽略。
        }
    }

    /**
     * 创建最原始的 JDBC 连接。
     *
     * <p>所有公开创建连接的方法最后都会走到这里，方便统一管理 URL、用户名、密码。</p>
     *
     * @return 原始 JDBC 连接
     * @throws SQLException 连接失败时抛出
     */
    private static Connection createRawConnection() throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.getUrl(), DatabaseConfig.getUser(), DatabaseConfig.getPassword());
    }

    /**
     * 尝试回滚事务。
     *
     * @param connection 当前连接
     */
    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // 如果 rollback 自己也失败，通常只能记录日志；本学习项目里保持简单。
        }
    }

    /**
     * 尝试恢复只读状态。
     *
     * @param connection 当前连接
     */
    private static void resetReadOnlyQuietly(Connection connection) {
        try {
            connection.setReadOnly(false);
        } catch (SQLFeatureNotSupportedException ignored) {
            // 少数驱动可能不支持只读设置，学习项目中可以忽略。
        } catch (SQLException ignored) {
            // 恢复只读状态失败时，关闭连接仍会释放当前连接。
        }
    }

    /**
     * JDBC 连接回调。
     *
     * <p>Java 自带的 Function 不能直接抛 SQLException，所以这里定义一个专门给 JDBC 使用的函数式接口。</p>
     *
     * @param <T> 回调返回值类型
     */
    @FunctionalInterface
    public interface ConnectionCallback<T> {
        /**
         * 使用传入的连接执行数据库操作。
         *
         * @param connection JDBC 连接
         * @return 执行结果
         * @throws SQLException 数据库操作失败时抛出
         */
        T doWithConnection(Connection connection) throws SQLException;
    }
}
