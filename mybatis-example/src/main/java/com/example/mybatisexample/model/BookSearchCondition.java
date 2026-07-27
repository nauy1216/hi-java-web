package com.example.mybatisexample.model;

import java.math.BigDecimal;

/**
 * 图书动态查询条件。
 */
public class BookSearchCondition {
    /**
     * 书名或 ISBN 关键字。
     */
    private String keyword;

    /**
     * 分类 ID。
     */
    private Long categoryId;

    /**
     * 图书状态。
     */
    private String status;

    /**
     * 最低价格。
     */
    private BigDecimal minPrice;

    /**
     * 最高价格。
     */
    private BigDecimal maxPrice;

    /**
     * 返回条数。
     */
    private int limit = 10;

    /**
     * 跳过条数。
     */
    private int offset = 0;

    /**
     * 获取关键字。
     *
     * @return 关键字
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * 设置关键字。
     *
     * @param keyword 关键字
     */
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    /**
     * 获取分类 ID。
     *
     * @return 分类 ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * 设置分类 ID。
     *
     * @param categoryId 分类 ID
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * 获取状态。
     *
     * @return 状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取最低价格。
     *
     * @return 最低价格
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * 设置最低价格。
     *
     * @param minPrice 最低价格
     */
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    /**
     * 获取最高价格。
     *
     * @return 最高价格
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    /**
     * 设置最高价格。
     *
     * @param maxPrice 最高价格
     */
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    /**
     * 获取返回条数。
     *
     * @return 返回条数
     */
    public int getLimit() {
        return limit;
    }

    /**
     * 设置返回条数。
     *
     * @param limit 返回条数
     */
    public void setLimit(int limit) {
        this.limit = limit;
    }

    /**
     * 获取跳过条数。
     *
     * @return 跳过条数
     */
    public int getOffset() {
        return offset;
    }

    /**
     * 设置跳过条数。
     *
     * @param offset 跳过条数
     */
    public void setOffset(int offset) {
        this.offset = offset;
    }
}
