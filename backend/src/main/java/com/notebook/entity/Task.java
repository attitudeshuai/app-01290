package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 任务实体类
 */
@Data
@TableName("task")
public class Task implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务名称 */
    private String taskName;

    /** 任务描述 */
    private String taskDesc;

    /** 关联课程ID */
    private Long courseId;

    /** 创建教师ID */
    private Long teacherId;

    /** 目标班级ID */
    private Long classId;

    /** 任务类型：1笔记提交 2笔记互评 */
    private Integer taskType;

    /** 截止时间 */
    private Date deadline;

    /** 状态：0关闭 1进行中 2已结束 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    // ========== 非数据库字段 ==========
    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String teacherName;

    @TableField(exist = false)
    private String className;

    @TableField(exist = false)
    private Integer submitCount;

    @TableField(exist = false)
    private Integer totalCount;
}
