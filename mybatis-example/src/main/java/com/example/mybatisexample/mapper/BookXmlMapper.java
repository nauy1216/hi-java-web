package com.example.mybatisexample.mapper;

import com.example.mybatisexample.model.Book;
import com.example.mybatisexample.model.BookDetail;
import com.example.mybatisexample.model.BookSearchCondition;
import com.example.mybatisexample.model.CategoryBookCount;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * XML 方式编写 SQL 的图书 Mapper。
 */
public interface BookXmlMapper {
    /**
     * 新增图书。
     *
     * @param book 图书对象
     * @return 影响行数
     */
    int insert(Book book);

    /**
     * 按 ID 查询图书。
     *
     * @param id 图书 ID
     * @return 图书对象
     */
    Book selectById(long id);

    /**
     * 按 ISBN 查询图书。
     *
     * @param isbn ISBN
     * @return 图书对象
     */
    Book selectByIsbn(String isbn);

    /**
     * 按书名关键字查询图书。
     *
     * @param keyword 书名关键字
     * @param limit 返回条数
     * @param offset 跳过条数
     * @return 图书列表
     */
    List<Book> selectByTitleKeyword(@Param("keyword") String keyword, @Param("limit") int limit, @Param("offset") int offset);

    /**
     * 根据动态条件查询图书。
     *
     * @param condition 查询条件
     * @return 图书列表
     */
    List<Book> search(BookSearchCondition condition);

    /**
     * 查询图书详情。
     *
     * @param keyword 书名关键字
     * @param limit 返回条数
     * @return 图书详情列表
     */
    List<BookDetail> selectBookDetails(@Param("keyword") String keyword, @Param("limit") int limit);

    /**
     * 按分类统计图书数量。
     *
     * @return 分类统计结果
     */
    List<CategoryBookCount> countByCategory();

    /**
     * 查询已发布图书并按 ID 作为 Map 的 key。
     *
     * @return 以图书 ID 为 key 的图书 Map
     */
    @MapKey("id")
    Map<Long, Book> selectPublishedBookMap();

    /**
     * 修改图书价格。
     *
     * @param isbn ISBN
     * @param price 新价格
     * @return 影响行数
     */
    int updatePriceByIsbn(@Param("isbn") String isbn, @Param("price") BigDecimal price);

    /**
     * 按 ISBN 删除图书。
     *
     * @param isbn ISBN
     * @return 影响行数
     */
    int deleteByIsbn(String isbn);
}
