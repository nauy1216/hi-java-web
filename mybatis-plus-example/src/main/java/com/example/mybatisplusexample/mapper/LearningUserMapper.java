package com.example.mybatisplusexample.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mybatisplusexample.model.LearningUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 学习用户 Mapper，主要功能由 BaseMapper 提供。
 */
public interface LearningUserMapper extends BaseMapper<LearningUser> {
    /**
     * 测试清理需要绕过逻辑删除，因此明确编写物理删除 SQL。
     */
    @Delete("DELETE FROM mp_learning_user WHERE username LIKE CONCAT(#{prefix}, '%')")
    int physicallyDeleteByUsernamePrefix(@Param("prefix") String prefix);
}
