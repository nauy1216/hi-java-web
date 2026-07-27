package com.example.mybatisexample.model;

/**
 * 读者模型。
 */
public class Reader {
    /**
     * 读者 ID。
     */
    private Long id;

    /**
     * 读者编号。
     */
    private String readerNo;

    /**
     * 姓名。
     */
    private String name;

    /**
     * 手机号。
     */
    private String phone;

    /**
     * 读者等级 ID。
     */
    private Long levelId;

    /**
     * 状态。
     */
    private String status;

    /**
     * 获取读者 ID。
     *
     * @return 读者 ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置读者 ID。
     *
     * @param id 读者 ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取读者编号。
     *
     * @return 读者编号
     */
    public String getReaderNo() {
        return readerNo;
    }

    /**
     * 设置读者编号。
     *
     * @param readerNo 读者编号
     */
    public void setReaderNo(String readerNo) {
        this.readerNo = readerNo;
    }

    /**
     * 获取姓名。
     *
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置姓名。
     *
     * @param name 姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取手机号。
     *
     * @return 手机号
     */
    public String getPhone() {
        return phone;
    }

    /**
     * 设置手机号。
     *
     * @param phone 手机号
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * 获取读者等级 ID。
     *
     * @return 读者等级 ID
     */
    public Long getLevelId() {
        return levelId;
    }

    /**
     * 设置读者等级 ID。
     *
     * @param levelId 读者等级 ID
     */
    public void setLevelId(Long levelId) {
        this.levelId = levelId;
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
