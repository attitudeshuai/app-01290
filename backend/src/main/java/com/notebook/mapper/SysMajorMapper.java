package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.SysMajor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 专业Mapper接口
 */
@Mapper
public interface SysMajorMapper extends BaseMapper<SysMajor> {

    /**
     * 查询所有专业（带院系名称）
     */
    List<SysMajor> selectAllWithDept();

    /**
     * 根据院系ID查询专业
     */
    List<SysMajor> selectByDeptId(@Param("deptId") Long deptId);

    /**
     * 检查专业是否被课程使用
     */
    int countCoursesByMajorId(@Param("majorId") Long majorId);
}
