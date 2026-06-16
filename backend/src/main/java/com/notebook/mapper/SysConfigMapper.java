package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.SysConfig;
import org.apache.ibatis.annotations.Param;

/**
 * 系统配置Mapper接口
 */
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    /**
     * 根据key获取配置值
     */
    String selectValueByKey(@Param("configKey") String configKey);
}
