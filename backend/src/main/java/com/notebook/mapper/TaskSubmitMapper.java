package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.entity.TaskSubmit;
import org.apache.ibatis.annotations.Param;

/**
 * 任务提交Mapper接口
 */
public interface TaskSubmitMapper extends BaseMapper<TaskSubmit> {

    /**
     * 分页查询任务提交列表
     */
    IPage<TaskSubmit> selectSubmitPage(Page<TaskSubmit> page, @Param("taskId") Long taskId);

    /**
     * 统计任务提交数量
     */
    Integer countByTaskId(@Param("taskId") Long taskId);
}
