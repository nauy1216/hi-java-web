package com.example.minimybatis.test.fixture;

import java.util.List;

/**
 * 测试用 Mapper 接口。
 */
public interface BookMapper {
    /**
     * 按 ID 查询图书。
     *
     * @param id 图书 ID
     * @return 图书对象
     */
    Book selectById(Long id);

    /**
     * 按状态查询图书。
     *
     * @param status 图书状态
     * @return 图书列表
     */
    List<Book> selectByStatus(String status);

    /**
     * 按条件查询图书。
     *
     * @param condition 查询条件
     * @return 图书列表
     */
    List<Book> selectByCondition(BookCondition condition);

    /**
     * 新增图书。
     *
     * @param book 图书对象
     * @return 影响行数
     */
    int insert(Book book);

    /**
     * 按 ID 修改图书标题。
     *
     * @param book 图书对象
     * @return 影响行数
     */
    int updateTitleById(Book book);

    /**
     * 按 ID 删除图书。
     *
     * @param id 图书 ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
