package com.notebook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.entity.SysLog;

/**
 * 系统日志服务接口
 */
public interface SysLogService {

    /**
     * 保存登录日志
     */
    void saveLoginLog(String username, boolean success, String message);

    /**
     * 保存操作日志
     */
    void saveOperationLog(String operation, String method, String params, long executeTime, Long userId, String username, String ip);

    /**
     * 保存异常日志
     */
    void saveExceptionLog(String operation, String method, String params, String errorMsg, Long userId, String username, String ip);

    /**
     * 分页查询日志
     */
    IPage<SysLog> getLogPage(Integer pageNum, Integer pageSize, Integer logType, 
                             String username, String startTime, String endTime);
}
