package com.study.myshop.repository;

import com.study.myshop.po.RolePO;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.PermissionVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-23 20:35
 */
@Repository
public interface RoleMapper {

    /***
     * 按照员工id查询角色列表
     *  提供给Admin持久层使用的
     * @param adminId 用户id
     * @return 角色
     */
    List<RolePO> selectRolePoListByAdminId(@Param("adminId") Integer adminId);


    /***
     * 选择按操作 URL 列出的角色列表
     * @param operateUrl 路径
     * @return 角色
     */
    List<RolePO> selectRoleListByOperateUrl(@Param("operateUrl")String operateUrl);


    /***
     * 按照用户Id删除角色
     * @param adminId 用户id
     * @return boolean
     */
    Boolean deleteRoleByAdminId(@Param("adminId") Integer adminId);


    /***
     *  查询所用的用户角色
     * @return list
     */
    List<RolePO> selectRoleList();

    /***
     * 按照用户id获取所有角色身份与当前员工拥有的角色
     * @param adminId 用户id
     * @return 所有身份列表以及当前员工拥有的角色
     */
    List<AdminRoleVo> selectAdminRoleVo(@Param("adminId") Integer adminId);

    /***
     * 统计角色数量-支持keyWords
     * @param keyWords 角色名称关键字
     * @return 数量
     */
    Integer selectRoleCount(@Param("keyWords") String keyWords);

    /***
     * 分页查询角色列表-支持keyWords
     * @param keyWords 角色名称关键字
     * @param offset limit 起始行
     * @param rows 每页行数
     * @return 角色列表
     */
    List<RolePO> selectRoleListByPage(@Param("keyWords") String keyWords,
                                      @Param("offset") Integer offset,
                                      @Param("rows") Integer rows);

    /***
     * 按照角色编号查询角色
     * @param roleId 角色编号
     * @return RolePO
     */
    RolePO selectRoleById(@Param("roleId") Integer roleId);

    /***
     * 新增角色，使用 useGeneratedKeys 回填 roleId
     * @param roleVo 角色表单数据
     */
    void insertRole(@Param("role") AddRoleVo roleVo);

    /***
     * 修改角色名称
     * @param roleVo 角色表单数据
     * @return 是否修改成功
     */
    Boolean updateRoleByRoleVo(@Param("roleVo") AddRoleVo roleVo);

    /***
     * 删除角色本身
     * @param roleId 角色编号
     * @return 是否删除成功
     */
    Boolean deleteRoleById(@Param("roleId") Integer roleId);

    /***
     * 删除角色-权限关联（删除角色和重新分配权限时都要用）
     * @param roleId 角色编号
     */
    void deleteRolePermissionByRoleId(@Param("roleId") Integer roleId);

    /***
     * 删除角色-员工关联（删除角色前必须先删，否则外键约束报错）
     * @param roleId 角色编号
     */
    void deleteAdminRoleByRoleId(@Param("roleId") Integer roleId);

    /***
     * 批量写入角色-权限关联
     * @param roleVo 角色表单数据
     */
    void insertRolePermission(@Param("roleVo") AddRoleVo roleVo);

    /***
     * 查询全部权限以及当前角色已拥有的权限
     * roleId 传 null 时表示新增角色，所有权限均未选中
     * @param roleId 角色编号
     * @return 权限列表（含 has 标记）
     */
    List<PermissionVo> selectPermissionVoList(@Param("roleId") Integer roleId);

    /***
     * 统计仍拥有该角色的员工数量，用于删除前保护
     * @param roleId 角色编号
     * @return 员工数量
     */
    Integer selectAdminCountByRoleId(@Param("roleId") Integer roleId);

}
