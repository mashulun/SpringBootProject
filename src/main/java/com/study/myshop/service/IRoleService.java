package com.study.myshop.service;

import com.study.myshop.po.RolePO;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.RoleVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 16:24
 */
public interface IRoleService {
    /***
     * 获取所有的角色列表
     * @return RoleList
     */
    List<RolePO> getRoleList();


    /***
     *  获取用户角色信息
     * @param adminId 用户id
     * @return AdminRoleVo
     */
    List<AdminRoleVo> getAdminRole(Integer adminId);

    /***
     * 获取角色分页数据（列表、当前页、总页数、关键字）
     * @param keyWords 检索关键字
     * @param page 当前页码
     * @return 分页结果Map
     */
    Map<String, Object> getRolePageData(String keyWords, Integer page);

    /***
     * 获取角色信息以及全部权限树（含当前角色的选中状态）
     * roleId 为 null 时用于新增页面
     * @param roleId 角色编号
     * @return RoleVo
     */
    RoleVo getRole(Integer roleId);

    /***
     * 新增角色并分配权限
     * @param roleVo 角色表单数据
     */
    @Transactional(rollbackFor = Exception.class)
    void addRoleInfo(AddRoleVo roleVo);

    /***
     * 修改角色名称并重新分配权限
     * @param roleVo 角色表单数据
     */
    @Transactional(rollbackFor = Exception.class)
    void putRoleByRoleVo(AddRoleVo roleVo);

    /***
     * 删除角色，同时清理员工-角色、角色-权限关联
     * @param roleId 角色编号
     * @return 是否删除成功
     */
    @Transactional(rollbackFor = Exception.class)
    Boolean removeRoleByRoleId(Integer roleId);
}
