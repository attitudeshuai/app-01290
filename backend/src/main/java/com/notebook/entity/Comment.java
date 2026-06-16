package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 评论实体类
 */
@Data
@TableName("comment")
public class Comment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 笔记ID */
    private Long noteId;

    /** 评论者ID */
    private Long userId;

    /** 评论内容 */
    private String content;

    /** 父评论ID(回复) */
    private Long parentId;

    /** 被回复用户ID */
    private Long replyUserId;

    /** 类型：1评论 2提问 */
    private Integer commentType;

    /** 状态：0删除 1正常 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    // ========== 非数据库字段 ==========
    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String userAvatar;

    @TableField(exist = false)
    private String replyUserName;

    @TableField(exist = false)
    private List<Comment> replies;

    /** 教师回复内容(用于提问) */
    @TableField(exist = false)
    private String replyContent;

    /** 笔记标题(用于提问列表) */
    @TableField(exist = false)
    private String noteTitle;
}
