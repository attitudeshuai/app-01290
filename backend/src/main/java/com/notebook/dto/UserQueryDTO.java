package com.notebook.dto;

import lombok.Data;

/**
 * 用户查询DTO
 */
@Data
public class UserQueryDTO {

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 角色ID */
    private Integer roleId;

    /** 状态 */
    private Integer status;

    /** 院系ID */
    private Long deptId;

    /** 班级ID */
    private Long classId;

    /** 当前页 */
    private Integer pageNum = 1;

    /** 每页大小 */
    private Integer pageSize = 10;
}
