package com.example.mybatisexample.model;

/**
 * 分类图书数量统计结果。
 */
public class CategoryBookCount {
    /**
     * 分类 ID。
     */
    private Long categoryId;

    /**
     * 分类名称。
     */
    private String categoryName;

    /**
     * 图书数量。
     */
    private long bookCount;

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
     * 获取图书数量。
     *
     * @return 图书数量
     */
    public long getBookCount() {
        return bookCount;
    }

    /**
     * 设置图书数量。
     *
     * @param bookCount 图书数量
     */
    public void setBookCount(long bookCount) {
        this.bookCount = bookCount;
    }
}
