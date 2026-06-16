package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 专业实体类
 */
@Data
@TableName("sys_major")
public class SysMajor implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 专业名称 */
    private String majorName;

    /** 专业编码 */
    private String majorCode;

    /** 所属院系ID */
    private Long deptId;

    /** 排序 */
    private Integer sortOrder;

    /** 状态：0禁用 1启用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 院系名称(非数据库字段) */
    @TableField(exist = false)
    private String deptName;
}
