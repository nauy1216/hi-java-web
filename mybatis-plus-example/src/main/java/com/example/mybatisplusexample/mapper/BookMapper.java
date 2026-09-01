package com.example.mybatisplusexample.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mybatisplusexample.model.Book;

/**
 * 继承 BaseMapper 后自动获得单表 CRUD 方法，无需编写 XML。
 */
public interface BookMapper extends BaseMapper<Book> {
}
