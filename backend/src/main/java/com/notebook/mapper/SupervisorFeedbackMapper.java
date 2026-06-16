package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.entity.SupervisorFeedback;
import org.apache.ibatis.annotations.Param;

/**
 * 督导反馈Mapper接口
 */
public interface SupervisorFeedbackMapper extends BaseMapper<SupervisorFeedback> {

    /**
     * 分页查询反馈列表(带关联信息)
     */
    IPage<SupervisorFeedback> selectFeedbackPage(Page<SupervisorFeedback> page, 
                                                  @Param("supervisorId") Long supervisorId,
                                                  @Param("status") Integer status);
}
