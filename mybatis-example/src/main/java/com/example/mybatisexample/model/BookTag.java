package com.example.mybatisexample.model;

/**
 * 图书标签模型。
 */
public class BookTag {
    /**
     * 标签 ID。
     */
    private Long id;

    /**
     * 标签编码。
     */
    private String tagCode;

    /**
     * 标签名称。
     */
    private String tagName;

    /**
     * 状态。
     */
    private String status;

    /**
     * 获取标签 ID。
     *
     * @return 标签 ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置标签 ID。
     *
     * @param id 标签 ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取标签编码。
     *
     * @return 标签编码
     */
    public String getTagCode() {
        return tagCode;
    }

    /**
     * 设置标签编码。
     *
     * @param tagCode 标签编码
     */
    public void setTagCode(String tagCode) {
        this.tagCode = tagCode;
    }

    /**
     * 获取标签名称。
     *
     * @return 标签名称
     */
    public String getTagName() {
        return tagName;
    }

    /**
     * 设置标签名称。
     *
     * @param tagName 标签名称
     */
    public void setTagName(String tagName) {
        this.tagName = tagName;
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
