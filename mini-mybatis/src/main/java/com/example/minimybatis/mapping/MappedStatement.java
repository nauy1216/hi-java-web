package com.example.minimybatis.mapping;

/**
 * 一条 Mapper SQL 的内存表示。
 */
public class MappedStatement {
    /**
     * Mapper 命名空间。
     */
    private final String namespace;

    /**
     * statement 原始 ID。
     */
    private final String id;

    /**
     * statementId，格式通常是 namespace + "." + id。
     */
    private final String statementId;

    /**
     * SQL 命令类型。
     */
    private final SqlCommandType sqlCommandType;

    /**
     * 原始 SQL，可能包含 #{param} 占位符。
     */
    private final String sql;

    /**
     * 参数类型。
     */
    private final Class<?> parameterType;

    /**
     * 返回值类型。
     */
    private final Class<?> resultType;

    /**
     * 简化版 resultMap。
     */
    private final ResultMap resultMap;

    /**
     * 是否使用数据库生成的主键。
     */
    private final boolean useGeneratedKeys;

    /**
     * 生成主键要写回的 Java 属性名。
     */
    private final String keyProperty;

    /**
     * 生成主键对应的数据库列名。
     */
    private final String keyColumn;

    /**
     * 创建 SQL 映射。
     *
     * @param namespace Mapper 命名空间
     * @param id statement 原始 ID
     * @param statementId SQL 映射 ID
     * @param sqlCommandType SQL 命令类型
     * @param sql 原始 SQL
     * @param parameterType 参数类型
     * @param resultType 返回值类型
     * @param resultMap 简化版 resultMap
     * @param useGeneratedKeys 是否使用数据库生成的主键
     * @param keyProperty 生成主键要写回的 Java 属性名
     * @param keyColumn 生成主键对应的数据库列名
     */
    public MappedStatement(String namespace,
                           String id,
                           String statementId,
                           SqlCommandType sqlCommandType,
                           String sql,
                           Class<?> parameterType,
                           Class<?> resultType,
                           ResultMap resultMap,
                           boolean useGeneratedKeys,
                           String keyProperty,
                           String keyColumn) {
        this.namespace = namespace;
        this.id = id;
        this.statementId = statementId;
        this.sqlCommandType = sqlCommandType;
        this.sql = sql;
        this.parameterType = parameterType;
        this.resultType = resultType;
        this.resultMap = resultMap;
        this.useGeneratedKeys = useGeneratedKeys;
        this.keyProperty = keyProperty;
        this.keyColumn = keyColumn;
    }

    /**
     * 获取 Mapper 命名空间。
     *
     * @return Mapper 命名空间
     */
    public String getNamespace() {
        return namespace;
    }

    /**
     * 获取 statement 原始 ID。
     *
     * @return statement 原始 ID
     */
    public String getId() {
        return id;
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
     * 获取 SQL 命令类型。
     *
     * @return SQL 命令类型
     */
    public SqlCommandType getSqlCommandType() {
        return sqlCommandType;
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
     * 获取参数类型。
     *
     * @return 参数类型
     */
    public Class<?> getParameterType() {
        return parameterType;
    }

    /**
     * 获取返回值类型。
     *
     * @return 返回值类型
     */
    public Class<?> getResultType() {
        return resultType;
    }

    /**
     * 获取简化版 resultMap。
     *
     * @return 简化版 resultMap
     */
    public ResultMap getResultMap() {
        return resultMap;
    }

    /**
     * 判断是否使用数据库生成的主键。
     *
     * @return 使用生成主键返回 true
     */
    public boolean isUseGeneratedKeys() {
        return useGeneratedKeys;
    }

    /**
     * 获取生成主键要写回的 Java 属性名。
     *
     * @return Java 属性名
     */
    public String getKeyProperty() {
        return keyProperty;
    }

    /**
     * 获取生成主键对应的数据库列名。
     *
     * @return 数据库列名
     */
    public String getKeyColumn() {
        return keyColumn;
    }
}
