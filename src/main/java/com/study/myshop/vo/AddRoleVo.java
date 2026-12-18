package com.study.myshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 新增/修改角色时接收表单数据的VO
 * 表单中 name="permissions" 的复选框会自动封装到 Integer[] permissions
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddRoleVo implements Serializable {

    private static final long serialVersionUID = 2817345091267384112L;

    /**
     * 角色编号：新增时为空，修改时必填
     */
    private Integer roleId;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    /**
     * 勾选的权限编号集合（包含父级菜单权限和子级操作权限）
     */
    private Integer[] permissions;
}
