package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名/账号 */
    private String username;

    /** 密码(MD5加密) */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 角色ID */
    private Integer roleId;

    /** 所属院系ID */
    private Long deptId;

    /** 所属班级ID */
    private Long classId;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 状态：0待审核 1正常 2禁用 3已驳回 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 最后登录时间 */
    private Date lastLoginTime;

    /** 角色名称(非数据库字段) */
    @TableField(exist = false)
    private String roleName;

    /** 院系名称(非数据库字段) */
    @TableField(exist = false)
    private String deptName;

    /** 班级名称(非数据库字段) */
    @TableField(exist = false)
    private String className;
}
