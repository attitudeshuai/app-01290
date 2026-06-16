package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.Chapter;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 章节Mapper接口
 */
public interface ChapterMapper extends BaseMapper<Chapter> {

    /**
     * 查询课程的章节列表
     */
    List<Chapter> selectByCourseId(@Param("courseId") Long courseId);
}
