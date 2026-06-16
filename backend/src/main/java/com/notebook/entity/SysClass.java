package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 班级实体类
 */
@Data
@TableName("sys_class")
public class SysClass implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 班级名称 */
    private String className;

    /** 班级编码 */
    private String classCode;

    /** 所属院系ID */
    private Long deptId;

    /** 年级 */
    private String grade;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 院系名称(非数据库字段) */
    @TableField(exist = false)
    private String deptName;
}
