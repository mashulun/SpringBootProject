package com.study.myshop.service.impl;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.service.IRoleService;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.PermissionVo;
import com.study.myshop.vo.RoleVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 16:24
 */
@Service
public class RoleServiceImpl implements IRoleService {

    @Resource
    private RoleMapper roleMapper;

    /***
     * 获取所有的角色列表（提供给员工管理页面使用）
     * @return RoleList
     */
    @Override
    public List<RolePO> getRoleList() {
        return roleMapper.selectRoleList();
    }

    /***
     *  获取用户角色信息（提供给员工修改页面使用）
     * @param adminId 用户id
     * @return AdminRoleVo
     */
    @Override
    public  List<AdminRoleVo> getAdminRole(Integer adminId) {
        return roleMapper.selectAdminRoleVo(adminId);
    }

    /***
     * 获取角色分页数据，分页计算逻辑与员工管理保持一致
     * @param keyWords 检索关键字
     * @param page 当前页码
     * @return 分页结果Map，包含 roleList/page/allPage/keyWords
     */
    @Override
    public Map<String, Object> getRolePageData(String keyWords, Integer page) {
        // 页码校验：null、0、负数都按第一页处理
        if (page == null || page < 1) {
            page = 1;
        }
        // 每页条数，与员工管理一致
        int pageSize = 3;
        // 总记录数
        int count = roleMapper.selectRoleCount(keyWords);
        // 总页数，count 为 0 时也要保证至少 1 页
        int allPage = (count == 0) ? 1 : (count / pageSize + (count % pageSize > 0 ? 1 : 0));
        // 防止页码越界
        if (page > allPage) {
            page = allPage;
        }
        int start = (page - 1) * pageSize;
        List<RolePO> roleList = roleMapper.selectRoleListByPage(keyWords, start, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("roleList", roleList);
        result.put("page", page);
        result.put("allPage", allPage);
        result.put("keyWords", keyWords);
        return result;
    }

    /***
     * 获取角色详情和权限树
     * @param roleId 角色编号，新增页面传 null
     * @return RoleVo
     */
    @Override
    public RoleVo getRole(Integer roleId) {
        RoleVo roleVo = new RoleVo();
        // 新增角色时没有角色信息，只需要一份全部未选中的权限树
        if (roleId != null) {
            RolePO rolePO = roleMapper.selectRoleById(roleId);
            if (rolePO != null) {
                roleVo.setRoleId(rolePO.getRoleId());
                roleVo.setRoleName(rolePO.getRoleName());
            }
        }
        // 查询全部权限 + 当前角色的拥有标记，再组装成父子层级
        List<PermissionVo> permissionList = roleMapper.selectPermissionVoList(roleId);
        roleVo.setPermissionList(buildPermissionTree(permissionList));
        return roleVo;
    }

    /***
     * 把 permission 表的扁平结果按 pid 组装成权限树
     * 顶级权限 pid 为 null，子权限挂到对应父权限的 children 上
     */
    private List<PermissionVo> buildPermissionTree(List<PermissionVo> permissionList) {
        List<PermissionVo> tree = new ArrayList<>();
        if (CollectionUtils.isEmpty(permissionList)) {
            return tree;
        }
        // 先建立 id -> 节点 的索引，O(n) 完成父子挂载
        Map<Integer, PermissionVo> index = new HashMap<>();
        for (PermissionVo permission : permissionList) {
            permission.setChildren(new ArrayList<>());
            index.put(permission.getPermissionId(), permission);
        }
        for (PermissionVo permission : permissionList) {
            PermissionVo parent = permission.getPid() == null ? null : index.get(permission.getPid());
            if (parent == null) {
                // 顶级权限（或父节点数据异常）作为根节点
                tree.add(permission);
            } else {
                parent.getChildren().add(permission);
            }
        }
        return tree;
    }

    /***
     * 新增角色并写入选中的角色-权限关联
     * @param roleVo 角色表单数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRoleInfo(AddRoleVo roleVo) {
        // insertRole 使用 useGeneratedKeys 把自增 roleId 回填到 roleVo
        roleMapper.insertRole(roleVo);
        if (roleVo.getRoleId() != null
                && roleVo.getPermissions() != null
                && roleVo.getPermissions().length > 0) {
            roleMapper.insertRolePermission(roleVo);
        }
    }

    /***
     * 修改角色名称和权限：先删旧权限，再按勾选写入新权限
     * @param roleVo 角色表单数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putRoleByRoleVo(AddRoleVo roleVo) {
        Boolean updated = roleMapper.updateRoleByRoleVo(roleVo);
        if (updated != null && updated) {
            // 即使一个权限都没勾选，也要清空旧权限
            roleMapper.deleteRolePermissionByRoleId(roleVo.getRoleId());
            if (roleVo.getPermissions() != null && roleVo.getPermissions().length > 0) {
                roleMapper.insertRolePermission(roleVo);
            }
        }
    }

    /***
     * 删除角色：role 被 admin_role 和 role_permission 外键引用，
     * 必须按 子表 -> 父表 的顺序清理
     * @param roleId 角色编号
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeRoleByRoleId(Integer roleId) {
        roleMapper.deleteAdminRoleByRoleId(roleId);
        roleMapper.deleteRolePermissionByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }
}
