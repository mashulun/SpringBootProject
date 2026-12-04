package com.study.myshop.service.impl;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.service.IRoleService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.PageResult;
import com.study.myshop.vo.PermissionVo;
import com.study.myshop.vo.RoleVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 16:24
 */
@Service
public class RoleServiceImpl implements IRoleService {

    /**
     * 系统内置角色编号，禁止删除
     */
    private static final int BUILTIN_ADMIN_ROLE_ID = 1;

    @Resource
    private RoleMapper roleMapper;

    @Value("${myshop.page.size:3}")
    private int pageSize;

    /***
     * 获取所有角色列表（员工管理页面使用）
     */
    @Override
    public List<RolePO> getRoleList() {
        return roleMapper.selectRoleList();
    }

    /***
     * 获取员工角色信息（员工修改页面使用）
     */
    @Override
    public List<AdminRoleVo> getAdminRole(Integer adminId) {
        return roleMapper.selectAdminRoleVo(adminId);
    }

    /***
     * 获取角色分页数据
     */
    @Override
    public PageResult<RolePO> getRolePageData(String keyWords, Integer page) {
        int count = roleMapper.selectRoleCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);

        List<RolePO> roleList = roleMapper.selectRoleListByPage(keyWords, offset, pageSize);
        return new PageResult<>(roleList, current, allPage, pageSize, keyWords);
    }

    /***
     * 获取角色详情和权限树。roleId 为 null 时返回全部未选中的权限树
     */
    @Override
    public RoleVo getRole(Integer roleId) {
        RoleVo roleVo = new RoleVo();
        if (roleId != null) {
            RolePO rolePO = roleMapper.selectRoleById(roleId);
            if (rolePO != null) {
                roleVo.setRoleId(rolePO.getRoleId());
                roleVo.setRoleName(rolePO.getRoleName());
            }
        }
        List<PermissionVo> permissionList = roleMapper.selectPermissionVoList(roleId);
        roleVo.setPermissionList(buildPermissionTree(permissionList));
        return roleVo;
    }

    /***
     * 把扁平权限结果按 pid 组装成权限树，支持任意层级
     */
    private List<PermissionVo> buildPermissionTree(List<PermissionVo> permissionList) {
        List<PermissionVo> tree = new ArrayList<>();
        if (CollectionUtils.isEmpty(permissionList)) {
            return tree;
        }
        Map<Integer, PermissionVo> index = new HashMap<>();
        for (PermissionVo permission : permissionList) {
            permission.setChildren(new ArrayList<>());
            index.put(permission.getPermissionId(), permission);
        }
        for (PermissionVo permission : permissionList) {
            PermissionVo parent = permission.getPid() == null ? null : index.get(permission.getPid());
            if (parent == null) {
                tree.add(permission);
            } else {
                parent.getChildren().add(permission);
            }
        }
        return tree;
    }

    /***
     * 规范化权限选择：勾选子权限时自动补上父权限，保证菜单与URL权限一致
     */
    private Integer[] normalizePermissions(Integer[] permissions) {
        if (permissions == null || permissions.length == 0) {
            return permissions;
        }
        Set<Integer> ids = new LinkedHashSet<>(Arrays.asList(permissions));
        List<PermissionVo> allPermissions = roleMapper.selectPermissionVoList(null);
        if (!CollectionUtils.isEmpty(allPermissions)) {
            Map<Integer, Integer> parentMap = new HashMap<>();
            for (PermissionVo permission : allPermissions) {
                parentMap.put(permission.getPermissionId(), permission.getPid());
            }
            for (Integer permissionId : new ArrayList<>(ids)) {
                Integer parentId = parentMap.get(permissionId);
                if (parentId != null) {
                    ids.add(parentId);
                }
            }
        }
        return ids.toArray(new Integer[0]);
    }

    /***
     * 新增角色并写入权限关联
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRoleInfo(AddRoleVo roleVo) {
        roleVo.setPermissions(normalizePermissions(roleVo.getPermissions()));
        roleMapper.insertRole(roleVo);
        if (roleVo.getRoleId() != null
                && roleVo.getPermissions() != null
                && roleVo.getPermissions().length > 0) {
            roleMapper.insertRolePermission(roleVo);
        }
    }

    /***
     * 修改角色名称并重新分配权限
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putRoleByRoleVo(AddRoleVo roleVo) {
        Boolean updated = roleMapper.updateRoleByRoleVo(roleVo);
        if (updated != null && updated) {
            roleMapper.deleteRolePermissionByRoleId(roleVo.getRoleId());
            roleVo.setPermissions(normalizePermissions(roleVo.getPermissions()));
            if (roleVo.getPermissions() != null && roleVo.getPermissions().length > 0) {
                roleMapper.insertRolePermission(roleVo);
            }
        }
    }

    /***
     * 删除角色。内置角色和仍被员工使用的角色禁止删除
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeRoleByRoleId(Integer roleId) {
        if (roleId == null) {
            return false;
        }
        if (roleId == BUILTIN_ADMIN_ROLE_ID) {
            throw new IllegalStateException("系统内置角色不允许删除");
        }
        Integer adminCount = roleMapper.selectAdminCountByRoleId(roleId);
        if (adminCount != null && adminCount > 0) {
            throw new IllegalStateException("该角色下仍有 " + adminCount + " 名员工，请先调整员工角色");
        }
        // 正常情况下 adminCount 为 0，这里保留清理语句防止并发分配带来的脏数据
        roleMapper.deleteAdminRoleByRoleId(roleId);
        roleMapper.deleteRolePermissionByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }
}
