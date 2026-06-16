package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.entity.Task;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 任务Mapper接口
 */
public interface TaskMapper extends BaseMapper<Task> {

    /**
     * 分页查询任务列表(带关联信息)
     */
    IPage<Task> selectTaskPage(Page<Task> page, @Param("teacherId") Long teacherId, 
                               @Param("courseId") Long courseId, @Param("status") Integer status);

    /**
     * 查询学生的任务列表
     */
    IPage<Task> selectStudentTasks(Page<Task> page, @Param("classId") Long classId, 
                                   @Param("userId") Long userId);

    /**
     * 查询任务详情(带统计信息)
     */
    Task selectTaskById(@Param("id") Long id);
}
