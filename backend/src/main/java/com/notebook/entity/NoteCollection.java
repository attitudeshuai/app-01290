package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 笔记收藏实体类
 */
@Data
@TableName("note_collection")
public class NoteCollection implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 笔记ID */
    private Long noteId;

    /** 用户ID */
    private Long userId;

    /** 创建时间 */
    private Date createTime;
}
