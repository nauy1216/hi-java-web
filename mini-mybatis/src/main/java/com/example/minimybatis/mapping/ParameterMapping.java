package com.example.minimybatis.mapping;

/**
 * SQL 参数映射。
 */
public class ParameterMapping {
    /**
     * 参数在 PreparedStatement 中的位置，从 1 开始。
     */
    private final int index;

    /**
     * 参数名称。
     */
    private final String propertyName;

    /**
     * 创建参数映射。
     *
     * @param index 参数位置
     * @param propertyName 参数名称
     */
    public ParameterMapping(int index, String propertyName) {
        this.index = index;
        this.propertyName = propertyName;
    }

    /**
     * 获取参数位置。
     *
     * @return 参数位置
     */
    public int getIndex() {
        return index;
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
