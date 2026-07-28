package com.example.minimybatis.mapping;

/**
 * SQL 参数映射。
 */
public class ParameterMapping {
    /**
     * 参数名称。
     */
    private final String propertyName;

    /**
     * 创建参数映射。
     *
     * @param propertyName 参数名称
     */
    public ParameterMapping(String propertyName) {
        this.propertyName = propertyName;
    }

    /**
     * 获取参数名称。
     *
     * @return 参数名称
     */
    public String getPropertyName() {
        return propertyName;
    }
}
