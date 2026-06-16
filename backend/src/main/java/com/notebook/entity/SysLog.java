package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 系统日志实体类
 */
@Data
@TableName("sys_log")
public class SysLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 操作描述 */
    private String operation;

    /** 请求方法 */
    private String method;

    /** 请求参数 */
    private String params;

    /** IP地址 */
    private String ip;

    /** 日志类型：1登录 2操作 3异常 */
    private Integer logType;

    /** 结果：0失败 1成功 */
    private Integer resultStatus;

    /** 错误信息 */
    private String errorMsg;

    /** 执行时长(ms) */
    private Long executeTime;

    /** 创建时间 */
    private Date createTime;
}
