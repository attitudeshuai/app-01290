package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 章节实体类
 */
@Data
@TableName("chapter")
public class Chapter implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 章节名称 */
    private String chapterName;

    /** 章节序号 */
    private Integer chapterNo;

    /** 父章节ID */
    private Long parentId;

    /** 排序 */
    private Integer sortOrder;

    /** 创建时间 */
    private Date createTime;

    /** 课程名称(非数据库字段) */
    @TableField(exist = false)
    private String courseName;
}
