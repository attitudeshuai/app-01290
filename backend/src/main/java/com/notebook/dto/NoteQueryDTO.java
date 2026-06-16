package com.notebook.dto;

import lombok.Data;

/**
 * 笔记查询DTO
 */
@Data
public class NoteQueryDTO {

    /** 关键词(标题/内容) */
    private String keyword;

    /** 课程ID */
    private Long courseId;

    /** 章节ID */
    private Long chapterId;

    /** 笔记类型 */
    private Integer noteType;

    /** 状态 */
    private Integer status;

    /** 作者ID */
    private Long userId;

    /** 是否优质笔记 */
    private Integer isExcellent;

    /** 督导审核状态 */
    private Integer auditStatus;

    /** 当前页 */
    private Integer pageNum = 1;

    /** 每页大小 */
    private Integer pageSize = 10;
}
