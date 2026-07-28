package com.example.minimybatis.test.fixture;

import java.math.BigDecimal;

/**
 * 测试用图书模型。
 */
public class Book {
    /**
     * 图书 ID。
     */
    private Long id;

    /**
     * ISBN。
     */
    private String isbn;

    /**
     * 书名。
     */
    private String title;

    /**
     * 分类 ID。
     */
    private Long categoryId;

    /**
     * 出版社 ID。
     */
    private Long publisherId;

    /**
     * 图书价格。
     */
    private BigDecimal price;

    /**
     * 图书状态。
     */
    private String status;

    /**
     * 获取图书 ID。
     *
     * @return 图书 ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置图书 ID。
     *
     * @param id 图书 ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取 ISBN。
     *
     * @return ISBN
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * 设置 ISBN。
     *
     * @param isbn ISBN
     */
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    /**
     * 获取书名。
     *
     * @return 书名
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置书名。
     *
     * @param title 书名
     */
    public void setTitle(String title) {
        this.title = title;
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
     * 获取出版社 ID。
     *
     * @return 出版社 ID
     */
    public Long getPublisherId() {
        return publisherId;
    }

    /**
     * 设置出版社 ID。
     *
     * @param publisherId 出版社 ID
     */
    public void setPublisherId(Long publisherId) {
        this.publisherId = publisherId;
    }

    /**
     * 获取图书价格。
     *
     * @return 图书价格
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * 设置图书价格。
     *
     * @param price 图书价格
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * 获取图书状态。
     *
     * @return 图书状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置图书状态。
     *
     * @param status 图书状态
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
