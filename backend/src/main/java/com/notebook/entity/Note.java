package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 笔记实体类
 */
@Data
@TableName("note")
public class Note implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 笔记标题 */
    private String title;

    /** 笔记内容 */
    private String content;

    /** 重难点标注 */
    private String keyPoints;

    /** 创建者ID */
    private Long userId;

    /** 所属课程ID */
    private Long courseId;

    /** 所属章节ID */
    private Long chapterId;

    /** 笔记类型：1教师笔记 2学生笔记 3课件 4错题本 */
    private Integer noteType;

    /** 可见范围：1仅自己 2本班 3全年级 4公开 */
    private Integer visibility;

    /** 附件路径 */
    private String attachmentUrl;

    /** 状态：0草稿 1已发布 2已下架 3待审核 */
    private Integer status;

    /** 是否优质笔记 */
    private Integer isExcellent;

    /** 浏览量 */
    private Integer viewCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论数 */
    private Integer commentCount;

    /** 评分(教师批阅) */
    private BigDecimal score;

    /** 教师批注 */
    private String teacherComment;

    /** 督导审核状态 */
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 版本号 */
    private Integer version;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    // ========== 非数据库字段 ==========
    @TableField(exist = false)
    private String authorName;

    @TableField(exist = false)
    private String courseName;

    @TableField(exist = false)
    private String chapterName;

    @TableField(exist = false)
    private Boolean isLiked;

    @TableField(exist = false)
    private Boolean isCollected;
}
