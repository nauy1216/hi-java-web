package com.example.mybatisexample.model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * 图书主表模型。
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
     * 副标题。
     */
    private String subtitle;

    /**
     * 分类 ID。
     */
    private Long categoryId;

    /**
     * 出版社 ID。
     */
    private Long publisherId;

    /**
     * 出版日期。
     */
    private Date publishDate;

    /**
     * 语言。
     */
    private String language;

    /**
     * 版次。
     */
    private String edition;

    /**
     * 定价。
     */
    private BigDecimal price;

    /**
     * 页数。
     */
    private Integer pages;

    /**
     * 简介。
     */
    private String description;

    /**
     * 封面地址。
     */
    private String coverUrl;

    /**
     * 状态。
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
     * 获取副标题。
     *
     * @return 副标题
     */
    public String getSubtitle() {
        return subtitle;
    }

    /**
     * 设置副标题。
     *
     * @param subtitle 副标题
     */
    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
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
     * 获取出版日期。
     *
     * @return 出版日期
     */
    public Date getPublishDate() {
        return publishDate;
    }

    /**
     * 设置出版日期。
     *
     * @param publishDate 出版日期
     */
    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    /**
     * 获取语言。
     *
     * @return 语言
     */
    public String getLanguage() {
        return language;
    }

    /**
     * 设置语言。
     *
     * @param language 语言
     */
    public void setLanguage(String language) {
        this.language = language;
    }

    /**
     * 获取版次。
     *
     * @return 版次
     */
    public String getEdition() {
        return edition;
    }

    /**
     * 设置版次。
     *
     * @param edition 版次
     */
    public void setEdition(String edition) {
        this.edition = edition;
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
     * 获取页数。
     *
     * @return 页数
     */
    public Integer getPages() {
        return pages;
    }

    /**
     * 设置页数。
     *
     * @param pages 页数
     */
    public void setPages(Integer pages) {
        this.pages = pages;
    }

    /**
     * 获取简介。
     *
     * @return 简介
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置简介。
     *
     * @param description 简介
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 获取封面地址。
     *
     * @return 封面地址
     */
    public String getCoverUrl() {
        return coverUrl;
    }

    /**
     * 设置封面地址。
     *
     * @param coverUrl 封面地址
     */
    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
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
}
