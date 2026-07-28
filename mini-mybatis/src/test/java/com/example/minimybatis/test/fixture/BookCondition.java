package com.example.minimybatis.test.fixture;

/**
 * 测试用图书查询条件。
 */
public class BookCondition {
    /**
     * 图书状态。
     */
    private String status;

    /**
     * 返回条数。
     */
    private int limit;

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
}
