package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 任务提交实体类
 */
@Data
@TableName("task_submit")
public class TaskSubmit implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID */
    private Long taskId;

    /** 提交者ID */
    private Long userId;

    /** 关联笔记ID */
    private Long noteId;

    /** 提交内容(互评时为评语) */
    private String content;

    /** 互评分数 */
    private BigDecimal score;

    /** 状态：1已提交 2已批阅 */
    private Integer status;

    /** 提交时间 */
    private Date submitTime;

    // ========== 非数据库字段 ==========
    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String noteTitle;
}
