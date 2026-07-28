package com.example.minimybatis.mapping;

/**
 * resultMap 中的一条字段映射。
 */
public class ResultMapping {
    /**
     * 数据库列名。
     */
    private final String column;

    /**
     * Java 属性名。
     */
    private final String property;

    /**
     * 是否为主键映射。
     */
    private final boolean id;

    /**
     * 创建结果字段映射。
     *
     * @param column 数据库列名
     * @param property Java 属性名
     * @param id 是否为主键映射
     */
    public ResultMapping(String column, String property, boolean id) {
        this.column = column;
        this.property = property;
        this.id = id;
    }

    /**
     * 获取数据库列名。
     *
     * @return 数据库列名
     */
    public String getColumn() {
        return column;
    }

    /**
     * 获取 Java 属性名。
     *
     * @return Java 属性名
     */
    public String getProperty() {
        return property;
    }

    /**
     * 判断是否为主键映射。
     *
     * @return 是主键映射返回 true
     */
    public boolean isId() {
        return id;
    }
}
