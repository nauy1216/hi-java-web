package com.example.jdbcexample.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * JDBC SQL 日志工具。
 *
 * <p>原生 JDBC 不会自动打印 SQL，所以这里集中封装日志方法。
 * DAO 在执行 SQL 前打印 SQL 和参数，执行后打印耗时和结果。</p>
 */
public final class JdbcSqlLogger {
    private static final Logger log = LoggerFactory.getLogger(JdbcSqlLogger.class);

    private JdbcSqlLogger() {
    }

    /**
     * 打印即将执行的 SQL。
     *
     * @param sql SQL 文本
     * @param params 参数列表
     * @return 开始时间纳秒值，供执行后计算耗时
     */
    public static long before(String sql, Object... params) {
        String normalizedSql = sql.replaceAll("\\s+", " ").trim();
        log.info("[JDBC SQL] {}", normalizedSql);
        log.info("[JDBC PARAMS] {}", Arrays.toString(params));
        return System.nanoTime();
    }

    /**
     * 打印更新类 SQL 的执行结果。
     *
     * @param startNanos 开始时间
     * @param rows 影响行数
     */
    public static void afterUpdate(long startNanos, int rows) {
        log.info("[JDBC UPDATE] rows={}, cost={}ms", rows, elapsedMillis(startNanos));
    }

    /**
     * 打印查询类 SQL 的执行结果。
     *
     * @param startNanos 开始时间
     * @param rows 读取行数
     */
    public static void afterQuery(long startNanos, int rows) {
        log.info("[JDBC QUERY] rows={}, cost={}ms", rows, elapsedMillis(startNanos));
    }

    /**
     * 打印批处理执行结果。
     *
     * @param startNanos 开始时间
     * @param batchResults 每批影响行数
     */
    public static void afterBatch(long startNanos, int[] batchResults) {
        log.info("[JDBC BATCH] results={}, cost={}ms", Arrays.toString(batchResults), elapsedMillis(startNanos));
    }

    /**
     * 打印事务动作。
     *
     * @param action 事务动作
     */
    public static void transaction(String action) {
        log.info("[JDBC TX] {}", action);
    }

    private static long elapsedMillis(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
