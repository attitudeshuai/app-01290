package com.notebook.aspect;

import com.notebook.service.SysLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    @Autowired
    private SysLogService logService;

    /**
     * 切点：所有Controller的增删改方法
     */
    @Pointcut("execution(* com.notebook.controller..*.add*(..)) || " +
              "execution(* com.notebook.controller..*.create*(..)) || " +
              "execution(* com.notebook.controller..*.update*(..)) || " +
              "execution(* com.notebook.controller..*.delete*(..)) || " +
              "execution(* com.notebook.controller..*.audit*(..)) || " +
              "execution(* com.notebook.controller..*.review*(..)) || " +
              "execution(* com.notebook.controller..*.publish*(..)) || " +
              "execution(* com.notebook.controller..*.submit*(..)) || " +
              "execution(* com.notebook.controller..*.close*(..))")
    public void logPointcut() {}

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取方法信息
        MethodSignature signature = (MethodSignature) point.getSignature();
        String className = point.getTarget().getClass().getSimpleName();
        String methodName = signature.getName();
        String operation = getOperationDescription(className, methodName);
        String params = Arrays.toString(point.getArgs());
        
        // 在主线程中获取用户信息和IP地址（避免异步执行时ThreadLocal丢失）
        com.notebook.entity.SysUser currentUser = com.notebook.util.UserContext.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        String username = currentUser != null ? currentUser.getUsername() : null;
        String ip = com.notebook.service.impl.SysLogServiceImpl.getClientIp();

        try {
            Object result = point.proceed();
            long executeTime = System.currentTimeMillis() - startTime;
            
            // 记录操作日志，传递用户信息和IP
            logService.saveOperationLog(operation, signature.toString(), params, executeTime, userId, username, ip);
            
            return result;
        } catch (Exception e) {
            // 记录异常日志，传递用户信息和IP
            logService.saveExceptionLog(operation, signature.toString(), params, e.getMessage(), userId, username, ip);
            throw e;
        }
    }

    /**
     * 将方法名转换为中文描述
     */
    private String getOperationDescription(String className, String methodName) {
        // 模块映射
        String module = getModuleName(className);
        
        // 操作映射
        String action = getActionName(methodName);
        
        return module + action;
    }

    /**
     * 获取模块名称
     */
    private String getModuleName(String className) {
        if (className.contains("User")) return "用户管理-";
        if (className.contains("Course")) return "课程管理-";
        if (className.contains("Note")) return "笔记管理-";
        if (className.contains("Task")) return "任务管理-";
        if (className.contains("Comment")) return "评论管理-";
        if (className.contains("Department")) return "院系管理-";
        if (className.contains("Class")) return "班级管理-";
        if (className.contains("Major")) return "专业管理-";
        if (className.contains("Chapter")) return "章节管理-";
        if (className.contains("Config")) return "系统配置-";
        if (className.contains("Permission")) return "权限管理-";
        if (className.contains("Feedback")) return "反馈管理-";
        if (className.contains("Backup")) return "数据备份-";
        return "系统操作-";
    }

    /**
     * 获取操作名称
     */
    private String getActionName(String methodName) {
        String lowerMethod = methodName.toLowerCase();
        
        if (lowerMethod.contains("add") || lowerMethod.contains("create")) return "新增";
        if (lowerMethod.contains("update") || lowerMethod.contains("edit")) return "修改";
        if (lowerMethod.contains("delete") || lowerMethod.contains("remove")) return "删除";
        if (lowerMethod.contains("audit")) return "审核";
        if (lowerMethod.contains("review")) return "批阅";
        if (lowerMethod.contains("publish")) return "发布";
        if (lowerMethod.contains("submit")) return "提交";
        if (lowerMethod.contains("close")) return "关闭";
        if (lowerMethod.contains("assign")) return "分配";
        if (lowerMethod.contains("reply")) return "回复";
        if (lowerMethod.contains("backup")) return "备份";
        if (lowerMethod.contains("restore")) return "恢复";
        if (lowerMethod.contains("clean")) return "清理";
        
        return "操作";
    }
}
