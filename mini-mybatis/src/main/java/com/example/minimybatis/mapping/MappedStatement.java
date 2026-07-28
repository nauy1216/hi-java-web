package com.example.minimybatis.mapping;

/**
 * 一条 Mapper SQL 的内存表示。
 */
public class MappedStatement {
    /**
     * statementId，格式通常是 namespace + "." + id。
     */
    private final String statementId;

    /**
     * 原始 SQL，可能包含 #{param} 占位符。
     */
    private final String sql;

    /**
     * 返回值类型。
     */
    private final Class<?> resultType;

    /**
     * 创建 SQL 映射。
     *
     * @param statementId SQL 映射 ID
     * @param sql 原始 SQL
     * @param resultType 返回值类型
     */
    public MappedStatement(String statementId, String sql, Class<?> resultType) {
        this.statementId = statementId;
        this.sql = sql;
        this.resultType = resultType;
    }

    /**
     * 获取 SQL 映射 ID。
     *
     * @return SQL 映射 ID
     */
    public String getStatementId() {
        return statementId;
    }

    /**
     * 获取原始 SQL。
     *
     * @return 原始 SQL
     */
    public String getSql() {
        return sql;
    }

    /**
     * 获取返回值类型。
     *
     * @return 返回值类型
     */
    public Class<?> getResultType() {
        return resultType;
    }
}
