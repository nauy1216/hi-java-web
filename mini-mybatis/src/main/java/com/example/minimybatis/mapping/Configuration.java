package com.example.minimybatis.mapping;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * mini-mybatis 全局配置对象。
 */
public class Configuration {
    /**
     * JDBC 驱动类名。
     */
    private String jdbcDriver;

    /**
     * JDBC URL。
     */
    private String jdbcUrl;

    /**
     * 数据库用户名。
     */
    private String jdbcUsername;

    /**
     * 数据库密码。
     */
    private String jdbcPassword;

    /**
     * 所有 SQL 映射。
     */
    private final Map<String, MappedStatement> mappedStatements = new LinkedHashMap<>();

    /**
     * 所有 resultMap 映射。
     */
    private final Map<String, ResultMap> resultMaps = new LinkedHashMap<>();

    /**
     * 获取 JDBC 驱动类名。
     *
     * @return JDBC 驱动类名
     */
    public String getJdbcDriver() {
        return jdbcDriver;
    }

    /**
     * 设置 JDBC 驱动类名。
     *
     * @param jdbcDriver JDBC 驱动类名
     */
    public void setJdbcDriver(String jdbcDriver) {
        this.jdbcDriver = jdbcDriver;
    }

    /**
     * 获取 JDBC URL。
     *
     * @return JDBC URL
     */
    public String getJdbcUrl() {
        return jdbcUrl;
    }

    /**
     * 设置 JDBC URL。
     *
     * @param jdbcUrl JDBC URL
     */
    public void setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    /**
     * 获取数据库用户名。
     *
     * @return 数据库用户名
     */
    public String getJdbcUsername() {
        return jdbcUsername;
    }

    /**
     * 设置数据库用户名。
     *
     * @param jdbcUsername 数据库用户名
     */
    public void setJdbcUsername(String jdbcUsername) {
        this.jdbcUsername = jdbcUsername;
    }

    /**
     * 获取数据库密码。
     *
     * @return 数据库密码
     */
    public String getJdbcPassword() {
        return jdbcPassword;
    }

    /**
     * 设置数据库密码。
     *
     * @param jdbcPassword 数据库密码
     */
    public void setJdbcPassword(String jdbcPassword) {
        this.jdbcPassword = jdbcPassword;
    }

    /**
     * 注册一条 SQL 映射。
     *
     * @param mappedStatement SQL 映射
     */
    public void addMappedStatement(MappedStatement mappedStatement) {
        mappedStatements.put(mappedStatement.getStatementId(), mappedStatement);
    }

    /**
     * 注册一个 resultMap。
     *
     * @param resultMap resultMap 映射
     */
    public void addResultMap(ResultMap resultMap) {
        resultMaps.put(resultMap.getId(), resultMap);
    }

    /**
     * 根据 statementId 获取 SQL 映射。
     *
     * @param statementId SQL 映射 ID
     * @return SQL 映射
     */
    public MappedStatement getMappedStatement(String statementId) {
        MappedStatement mappedStatement = mappedStatements.get(statementId);
        if (mappedStatement == null) {
            throw new IllegalArgumentException("MappedStatement not found: " + statementId);
        }
        return mappedStatement;
    }

    /**
     * 根据 resultMapId 获取 resultMap。
     *
     * @param resultMapId resultMap 完整 ID
     * @return resultMap 映射
     */
    public ResultMap getResultMap(String resultMapId) {
        ResultMap resultMap = resultMaps.get(resultMapId);
        if (resultMap == null) {
            throw new IllegalArgumentException("ResultMap not found: " + resultMapId);
        }
        return resultMap;
    }
}
