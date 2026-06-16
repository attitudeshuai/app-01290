package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 课程实体类
 */
@Data
@TableName("course")
public class Course implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程编号 */
    private String courseCode;

    /** 课程名称 */
    private String courseName;

    /** 所属专业ID */
    private Long majorId;

    /** 所属专业名称(非数据库字段) */
    @TableField(exist = false)
    private String majorName;

    /** 授课教师ID */
    private Long teacherId;

    /** 学分 */
    private BigDecimal credit;

    /** 学时 */
    private Integer hours;

    /** 课程描述 */
    private String description;

    /** 状态：0禁用 1启用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 教师姓名(非数据库字段) */
    @TableField(exist = false)
    private String teacherName;
}
