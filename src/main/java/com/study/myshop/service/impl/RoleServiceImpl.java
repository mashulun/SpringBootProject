package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;
import com.study.myshop.po.AdminPO;
import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.security.PermissionInterceptor;
import com.study.myshop.service.IRoleService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.PageResult;
import com.study.myshop.vo.PermissionVo;
import com.study.myshop.vo.RoleVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
 * 角色服务实现。
 *
 * <p>核心职责：</p>
 * <ol>
 *   <li>角色 CRUD 与分页；</li>
 *   <li>把 permission 表的扁平结果组装成任意层级权限树；</li>
 *   <li>保存权限时补父权限，避免只勾子权限导致菜单不可见；</li>
 *   <li>删除角色时做内置角色和员工关联双重保护。</li>
 * </ol>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-27 16:24
 */
@Service
public class RoleServiceImpl implements IRoleService {

    /**
     * 系统内置角色编号，禁止删除和修改权限
     */
    private static final int BUILTIN_ADMIN_ROLE_ID = 1;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private PermissionInterceptor permissionInterceptor;

    @Value("${myshop.page.size:20}")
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

    /**
     * 获取角色分页数据。
     *
     * <p>先查总记录数算总页数，再修正越界页码，最后用 offset 查当前页。
     * pageSize 来自配置 myshop.page.size，便于统一调整。</p>
     *
     * @param keyWords 角色名称关键字，可为空
     * @param page     当前页码，可为空或越界
     * @return 统一分页结果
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

    /**
     * 获取角色详情与权限树。
     *
     * @param roleId 角色编号；新增页面传 null，此时只返回全部未选中的权限树
     * @return 角色 VO，含 roleId、roleName 和权限树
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

    /**
     * 把扁平权限结果按 pid 组装成权限树。
     *
     * <p>先用 id 建索引再遍历挂到父节点，时间复杂度 O(n)；
     * 不使用“pid 为 null 才是根节点”的假设，因此支持任意层级扩展。</p>
     *
     * @param permissionList Mapper 查询出的扁平权限列表
     * @return 树形权限列表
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

    /**
     * 规范化权限选择：勾选子权限时自动补上父权限。
     *
     * <p>原因：菜单可见性由 permission+menu 决定，URL 访问由 permission_operate 决定。
     * 若只分配子权限，用户能访问 URL 却看不到菜单，体验不一致。
     * 使用 LinkedHashSet 保证补权后顺序稳定，便于测试断言。</p>
     *
     * @param permissions 页面勾选的权限编号数组
     * @return 补齐父权限后的编号数组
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

    /**
     * 新增角色并写入权限关联。
     *
     * <p>insertRole 使用 useGeneratedKeys 把自增编号回填到 roleVo，
     * 随后才能用该编号写 role_permission。事务保证两步同成同败。</p>
     *
     * @param roleVo 角色表单数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRoleInfo(AddRoleVo roleVo) {
        requireBuiltinAdmin();
        roleVo.setPermissions(normalizePermissions(roleVo.getPermissions()));
        roleMapper.insertRole(roleVo);
        if (roleVo.getRoleId() != null
                && roleVo.getPermissions() != null
                && roleVo.getPermissions().length > 0) {
            roleMapper.insertRolePermission(roleVo);
        }
        clearPermissionCache();
    }

    /**
     * 修改角色名称并重新分配权限。
     *
     * <p>无论是否勾选权限都先删除旧关联，保证“取消全部权限”能生效；
     * 这也是员工管理历史上出过 BUG 的地方，这里从一开始就用正确写法。</p>
     *
     * @param roleVo 角色表单数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putRoleByRoleVo(AddRoleVo roleVo) {
        requireBuiltinAdmin();
        if (Integer.valueOf(BUILTIN_ADMIN_ROLE_ID).equals(roleVo.getRoleId())) {
            throw new BusinessException("ROLE_BUILTIN_EDIT", "系统内置角色不允许修改");
        }
        Boolean updated = roleMapper.updateRoleByRoleVo(roleVo);
        if (updated == null || !updated) {
            throw new BusinessException("ROLE_UPDATE_FAILED", "修改失败，角色不存在");
        }
        if (updated != null && updated) {
            roleMapper.deleteRolePermissionByRoleId(roleVo.getRoleId());
            roleVo.setPermissions(normalizePermissions(roleVo.getPermissions()));
            if (roleVo.getPermissions() != null && roleVo.getPermissions().length > 0) {
                roleMapper.insertRolePermission(roleVo);
            }
        }
        clearPermissionCache();
    }

    /**
     * 删除角色。
     *
     * <p>两道保护：</p>
     * <ol>
     *   <li>内置系统管理员角色（role_id=1）禁止删除，避免所有人失去入口；</li>
     *   <li>仍有员工关联的角色禁止删除，防止静默解除员工权限。</li>
     * </ol>
     * 校验通过后再按子表→父表顺序删除关联和角色本身。
     *
     * @param roleId 角色编号
     * @return 是否删除成功
     * @throws BusinessException 内置角色或仍被使用时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeRoleByRoleId(Integer roleId) {
        if (roleId == null) {
            return false;
        }
        requireBuiltinAdmin();
        if (Integer.valueOf(BUILTIN_ADMIN_ROLE_ID).equals(roleId)) {
            throw new BusinessException("ROLE_BUILTIN_DELETE", "系统内置角色不允许删除");
        }
        Integer adminCount = roleMapper.selectAdminCountByRoleId(roleId);
        if (adminCount != null && adminCount > 0) {
            throw new BusinessException("ROLE_HAS_ADMIN",
                    "该角色下仍有 " + adminCount + " 名员工，请先调整员工角色");
        }
        // 正常情况下 adminCount 为 0，这里保留清理语句防止并发分配带来的脏数据
        roleMapper.deleteAdminRoleByRoleId(roleId);
        roleMapper.deleteRolePermissionByRoleId(roleId);
        Boolean deleted = roleMapper.deleteRoleById(roleId);
        clearPermissionCache();
        return deleted;
    }

    private void clearPermissionCache() {
        if (permissionInterceptor != null) {
            permissionInterceptor.clearCache();
        }
    }

    /**
     * 角色定义（新增、改名、授权、删除）只能由系统管理员操作。
     *
     * <p>普通管理员即使被授予了 /role/* URL 权限，也不能借修改角色定义间接提权。</p>
     */
    private void requireBuiltinAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 无 Web 登录上下文时视为内部调用，避免定时任务等可信调用被误判为越权
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof AdminPO)) {
            return;
        }
        Integer adminId = ((AdminPO) authentication.getPrincipal()).getAdminId();
        List<RolePO> roles = roleMapper.selectRolePoListByAdminId(adminId);
        if (roles == null) {
            throw new BusinessException("ROLE_ADMIN_ONLY", "只有系统管理员可以维护角色定义");
        }
        for (RolePO role : roles) {
            if (role != null && Integer.valueOf(BUILTIN_ADMIN_ROLE_ID).equals(role.getRoleId())) {
                return;
            }
        }
        throw new BusinessException("ROLE_ADMIN_ONLY", "只有系统管理员可以维护角色定义");
    }
}
