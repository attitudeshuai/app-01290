package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.common.Constants;
import com.notebook.entity.SysLog;
import com.notebook.entity.SysUser;
import com.notebook.mapper.SysLogMapper;
import com.notebook.service.SysLogService;
import com.notebook.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 系统日志服务实现类
 */
@Service
public class SysLogServiceImpl implements SysLogService {

    @Autowired
    private SysLogMapper logMapper;

    @Override
    @Async
    public void saveLoginLog(String username, boolean success, String message) {
        SysLog log = new SysLog();
        log.setUsername(username);
        log.setOperation("用户登录");
        log.setLogType(Constants.LogType.LOGIN);
        log.setResultStatus(success ? 1 : 0);
        log.setErrorMsg(success ? null : message);
        log.setIp(getClientIp());
        log.setCreateTime(new Date());
        logMapper.insert(log);
    }

    @Override
    @Async
    public void saveOperationLog(String operation, String method, String params, long executeTime, Long userId, String username, String ip) {
        SysLog log = new SysLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setLogType(Constants.LogType.OPERATION);
        log.setResultStatus(1);
        log.setExecuteTime(executeTime);
        log.setIp(ip);
        log.setCreateTime(new Date());
        logMapper.insert(log);
    }

    @Override
    @Async
    public void saveExceptionLog(String operation, String method, String params, String errorMsg, Long userId, String username, String ip) {
        SysLog log = new SysLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setLogType(Constants.LogType.EXCEPTION);
        log.setResultStatus(0);
        log.setErrorMsg(errorMsg);
        log.setIp(ip);
        log.setCreateTime(new Date());
        logMapper.insert(log);
    }

    @Override
    public IPage<SysLog> getLogPage(Integer pageNum, Integer pageSize, Integer logType,
                                    String username, String startTime, String endTime) {
        Page<SysLog> page = new Page<>(pageNum, pageSize);
        return logMapper.selectLogPage(page, logType, username, startTime, endTime);
    }

    /**
     * 获取客户端IP（公共静态方法，供外部调用）
     */
    public static String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                // 处理多个IP的情况，取第一个
                if (ip != null && ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        } catch (Exception e) {
            // ignore
        }
        return "unknown";
    }
}
