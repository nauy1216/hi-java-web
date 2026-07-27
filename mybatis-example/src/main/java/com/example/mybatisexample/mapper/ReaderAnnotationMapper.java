package com.example.mybatisexample.mapper;

import com.example.mybatisexample.model.Reader;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 注解方式编写 SQL 的读者 Mapper。
 */
public interface ReaderAnnotationMapper {
    /**
     * 查询第一个正常状态的读者。
     *
     * @return 读者对象
     */
    @Select("""
            SELECT id, reader_no, name, phone, level_id, status
            FROM reader
            WHERE status = 'active'
            ORDER BY id ASC
            LIMIT 1
            """)
    @Results(id = "readerResultMap", value = {
            @Result(column = "id", property = "id", id = true),
            @Result(column = "reader_no", property = "readerNo"),
            @Result(column = "name", property = "name"),
            @Result(column = "phone", property = "phone"),
            @Result(column = "level_id", property = "levelId"),
            @Result(column = "status", property = "status")
    })
    Reader selectFirstActiveReader();

    /**
     * 查询正常状态读者数量。
     *
     * @return 读者数量
     */
    @Select("SELECT COUNT(*) FROM reader WHERE status = 'active'")
    long countActiveReaders();

    /**
     * 查询少量正常状态读者。
     *
     * @return 读者列表
     */
    @Select("""
            SELECT id, reader_no, name, phone, level_id, status
            FROM reader
            WHERE status = 'active'
            ORDER BY id ASC
            LIMIT 5
            """)
    @Results({
            @Result(column = "id", property = "id", id = true),
            @Result(column = "reader_no", property = "readerNo"),
            @Result(column = "name", property = "name"),
            @Result(column = "phone", property = "phone"),
            @Result(column = "level_id", property = "levelId"),
            @Result(column = "status", property = "status")
    })
    List<Reader> selectActiveReaders();
}
