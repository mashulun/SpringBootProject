package com.study.myshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限树节点VO：把 permission 表的父子结构直接渲染到页面
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionVo implements Serializable {

    private static final long serialVersionUID = -6320194753819273614L;

    /**
     * 权限编号
     */
    private Integer permissionId;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 父级权限编号，顶级权限为 null
     */
    private Integer pid;

    /**
     * 当前角色是否拥有该权限：非 null 表示拥有（页面复选框回显使用）
     */
    private Integer has;

    /**
     * 子权限集合，对应 permission.pid = permissionId 的记录
     */
    private List<PermissionVo> children = new ArrayList<>();
}
