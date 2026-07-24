package com.example.minispringmvc.test.demo;

/**
 * 老师示例模型。
 */
public class Teacher {
    private final Integer id;
    private final String name;
    private final String subject;
    private final String title;

    /**
     * 创建老师。
     *
     * @param id 主键 ID
     * @param name 姓名
     * @param subject 学科
     * @param title 职称
     */
    public Teacher(Integer id, String name, String subject, String title) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.title = title;
    }

    /**
     * 转成简化文本响应。
     *
     * @return 文本
     */
    public String toResponseText() {
        return id + "," + name + "," + subject + "," + title;
    }
}
