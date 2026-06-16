package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程Mapper接口
 */
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 分页查询课程列表(带教师信息)
     */
    IPage<Course> selectCoursePage(Page<Course> page, @Param("keyword") String keyword, @Param("teacherId") Long teacherId);

    /**
     * 查询教师的课程列表
     */
    List<Course> selectByTeacherId(@Param("teacherId") Long teacherId);

    /**
     * 查询所有启用的课程
     */
    List<Course> selectAllEnabled();
}
