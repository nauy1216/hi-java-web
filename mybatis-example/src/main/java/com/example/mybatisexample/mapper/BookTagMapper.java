package com.example.mybatisexample.mapper;

import com.example.mybatisexample.model.BookTag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 图书标签 Mapper。
 */
public interface BookTagMapper {
    /**
     * 批量新增标签。
     *
     * @param tags 标签列表
     * @return 影响行数
     */
    int batchInsert(@Param("tags") List<BookTag> tags);

    /**
     * 按标签编码前缀删除标签。
     *
     * @param tagCodePrefix 标签编码前缀
     * @return 影响行数
     */
    int deleteByCodePrefix(String tagCodePrefix);

    /**
     * 按标签编码前缀统计标签数量。
     *
     * @param tagCodePrefix 标签编码前缀
     * @return 标签数量
     */
    long countByCodePrefix(String tagCodePrefix);
}
