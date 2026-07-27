package com.example.mybatisexample.model;

import java.math.BigDecimal;

/**
 * 多表 JOIN 后的图书详情对象。
 */
public class BookDetail {
    /**
     * 图书 ID。
     */
    private Long bookId;

    /**
     * ISBN。
     */
    private String isbn;

    /**
     * 书名。
     */
    private String title;

    /**
     * 分类名称。
     */
    private String categoryName;

    /**
     * 出版社名称。
     */
    private String publisherName;

    /**
     * 作者列表。
     */
    private String authors;

    /**
     * 定价。
     */
    private BigDecimal price;

    /**
     * 可借副本数量。
     */
    private long availableCopyCount;

    /**
     * 获取图书 ID。
     *
     * @return 图书 ID
     */
    public Long getBookId() {
        return bookId;
    }

    /**
     * 设置图书 ID。
     *
     * @param bookId 图书 ID
     */
    public void setBookId(Long bookId) {
        this.bookId = bookId;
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
     * 获取分类名称。
     *
     * @return 分类名称
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * 设置分类名称。
     *
     * @param categoryName 分类名称
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * 获取出版社名称。
     *
     * @return 出版社名称
     */
    public String getPublisherName() {
        return publisherName;
    }

    /**
     * 设置出版社名称。
     *
     * @param publisherName 出版社名称
     */
    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    /**
     * 获取作者列表。
     *
     * @return 作者列表
     */
    public String getAuthors() {
        return authors;
    }

    /**
     * 设置作者列表。
     *
     * @param authors 作者列表
     */
    public void setAuthors(String authors) {
        this.authors = authors;
    }

    /**
     * 获取定价。
     *
     * @return 定价
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * 设置定价。
     *
     * @param price 定价
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * 获取可借副本数量。
     *
     * @return 可借副本数量
     */
    public long getAvailableCopyCount() {
        return availableCopyCount;
    }

    /**
     * 设置可借副本数量。
     *
     * @param availableCopyCount 可借副本数量
     */
    public void setAvailableCopyCount(long availableCopyCount) {
        this.availableCopyCount = availableCopyCount;
    }
}
