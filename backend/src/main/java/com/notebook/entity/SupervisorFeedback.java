package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 督导反馈实体类
 */
@Data
@TableName("supervisor_feedback")
public class SupervisorFeedback implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 督导ID */
    private Long supervisorId;

    /** 类型：1教学问题 2系统优化 */
    private Integer feedbackType;

    /** 标题 */
    private String title;

    /** 反馈内容 */
    private String content;

    /** 相关课程ID */
    private Long relatedCourseId;

    /** 相关教师ID */
    private Long relatedTeacherId;

    /** 改进建议 */
    private String suggestion;

    /** 状态：0待处理 1已处理 */
    private Integer status;

    /** 管理员回复 */
    private String replyContent;

    /** 回复时间 */
    private Date replyTime;

    /** 创建时间 */
    private Date createTime;

    // ========== 非数据库字段 ==========
    @TableField(exist = false)
    private String supervisorName;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String teacherName;
}
