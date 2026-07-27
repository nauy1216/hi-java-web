package com.example.jdbcexample.model;

import java.math.BigDecimal;

/**
 * 图书动态查询条件。
 *
 * <p>这个类用来演示 JDBC 中常见的“条件不固定”的查询场景。
 * 例如页面上有多个搜索框，用户可能只填书名，也可能同时填分类、价格、状态。</p>
 */
public class BookSearchCondition {
    private String keyword;
    private Long categoryId;
    private String status;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private int limit = 10;
    private int offset = 0;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }
}
