package com.example.jdbcexample.model;

import java.math.BigDecimal;

/**
 * 图书详情查询结果。
 *
 * <p>它不是单张表模型，而是多表 JOIN 之后给页面或接口使用的结果对象。</p>
 */
public class BookDetail {
    private Long bookId;
    private String isbn;
    private String title;
    private String categoryName;
    private String publisherName;
    private String authors;
    private BigDecimal price;
    private long availableCopyCount;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public long getAvailableCopyCount() {
        return availableCopyCount;
    }

    public void setAvailableCopyCount(long availableCopyCount) {
        this.availableCopyCount = availableCopyCount;
    }
}
