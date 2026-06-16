package com.notebook.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 注册请求DTO
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotNull(message = "请选择角色")
    private Integer roleId;

    /** 所属院系ID */
    private Long deptId;

    /** 所属班级ID(学生必填) */
    private Long classId;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;
}
