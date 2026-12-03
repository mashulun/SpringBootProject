package com.study.myshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 修改角色页面使用的VO：角色基本信息 + 全部权限树（含选中状态）
 * 与员工管理中的 AdminVo 配套 AdminRoleVo 的思路一致
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleVo implements Serializable {

    private static final long serialVersionUID = 6172893465021837641L;

    /**
     * 角色编号
     */
    private Integer roleId;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 全部权限（已按父子层级组装）
     */
    private List<PermissionVo> permissionList = new ArrayList<>();
}
