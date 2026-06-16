package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 院系实体类
 */
@Data
@TableName("sys_department")
public class SysDepartment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 院系名称 */
    private String deptName;

    /** 院系编码 */
    private String deptCode;

    /** 父级ID */
    private Long parentId;

    /** 排序 */
    private Integer sortOrder;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;
}
