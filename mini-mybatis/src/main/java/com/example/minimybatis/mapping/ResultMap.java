package com.example.minimybatis.mapping;

import java.util.List;

/**
 * resultMap 的内存表示。
 */
public class ResultMap {
    /**
     * resultMap 完整 ID，格式通常是 namespace + "." + id。
     */
    private final String id;

    /**
     * 当前 resultMap 要映射成的 Java 类型。
     */
    private final Class<?> type;

    /**
     * 字段映射列表。
     */
    private final List<ResultMapping> resultMappings;

    /**
     * 创建 resultMap。
     *
     * @param id resultMap 完整 ID
     * @param type Java 类型
     * @param resultMappings 字段映射列表
     */
    public ResultMap(String id, Class<?> type, List<ResultMapping> resultMappings) {
        this.id = id;
        this.type = type;
        this.resultMappings = resultMappings;
    }

    /**
     * 获取 resultMap 完整 ID。
     *
     * @return resultMap 完整 ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取 Java 类型。
     *
     * @return Java 类型
     */
    public Class<?> getType() {
        return type;
    }

    /**
     * 获取字段映射列表。
     *
     * @return 字段映射列表
     */
    public List<ResultMapping> getResultMappings() {
        return resultMappings;
    }
}
