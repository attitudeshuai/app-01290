package com.notebook.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 笔记请求DTO
 */
@Data
public class NoteDTO {

    private Long id;

    @NotBlank(message = "笔记标题不能为空")
    private String title;

    private String content;

    private String keyPoints;

    private Long courseId;

    private Long chapterId;

    /** 笔记类型：1教师笔记 2学生笔记 3课件 4错题本 */
    private Integer noteType;

    /** 可见范围：1仅自己 2本班 3全年级 4公开 */
    private Integer visibility;

    /** 附件路径 */
    private String attachmentUrl;

    /** 状态：0草稿 1已发布 */
    private Integer status;
}
