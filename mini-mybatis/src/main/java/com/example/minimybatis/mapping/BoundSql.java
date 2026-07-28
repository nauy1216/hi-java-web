package com.example.minimybatis.mapping;

import java.util.List;

/**
 * 解析后的 SQL。
 */
public class BoundSql {
    /**
     * JDBC 能执行的 SQL，其中 #{param} 已经被替换成 ?。
     */
    private final String sql;

    /**
     * 参数映射列表，顺序和 SQL 中 ? 的顺序一致。
     */
    private final List<ParameterMapping> parameterMappings;

    /**
     * 创建解析后的 SQL。
     *
     * @param sql JDBC SQL
     * @param parameterMappings 参数映射列表
     */
    public BoundSql(String sql, List<ParameterMapping> parameterMappings) {
        this.sql = sql;
        this.parameterMappings = parameterMappings;
    }

    /**
     * 获取 JDBC SQL。
     *
     * @return JDBC SQL
     */
    public String getSql() {
        return sql;
    }

    /**
     * 获取参数映射列表。
     *
     * @return 参数映射列表
     */
    public List<ParameterMapping> getParameterMappings() {
        return parameterMappings;
    }
}
