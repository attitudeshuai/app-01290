package com.notebook.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 任务请求DTO
 */
@Data
public class TaskDTO {

    private Long id;

    @NotBlank(message = "任务名称不能为空")
    private String taskName;

    private String taskDesc;

    private Long courseId;

    @NotNull(message = "请选择目标班级")
    private Long classId;

    /** 任务类型：1笔记提交 2笔记互评 */
    private Integer taskType;

    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date deadline;
}
