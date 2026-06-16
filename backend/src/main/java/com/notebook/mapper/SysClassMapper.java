package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.SysClass;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 班级Mapper接口
 */
public interface SysClassMapper extends BaseMapper<SysClass> {

    /**
     * 查询院系下的班级列表
     */
    List<SysClass> selectByDeptId(@Param("deptId") Long deptId);
}
