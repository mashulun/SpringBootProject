package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;
import com.study.myshop.po.AdminPO;
import com.study.myshop.po.RolePO;
import com.study.myshop.repository.AdminMapper;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.service.IAdminService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.AddAdminVo;
import com.study.myshop.vo.AdminVo;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 10:27
 */
@Service
public class AdminServiceImpl implements IAdminService {

    /**
     * 内置管理员账号与角色，禁止通过 Web 界面提权
     */
    private static final int BUILTIN_ADMIN_ID = 1;
    private static final int BUILTIN_ADMIN_ROLE_ID = 1;

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 每页条数，来自配置 myshop.page.size，默认 20
     */
    @Value("${myshop.page.size:20}")
    private int pageSize;

    /***
     * 获取员工的数据数量-支持keyWords
     */
    @Override
    public Integer getAdminCount(String keyWords) {
        return adminMapper.selectAdminCount(keyWords);
    }

    /***
     * 获取员工列表。SQL已排除密码列，无需再在内存中清空密码
     */
    @Override
    public List<AdminPO> getAdminList(String keyWords, Integer offset, Integer rows) {
        return adminMapper.selectAllAdmin(keyWords, offset, rows);
    }

    /**
     * 校验原密码，供本人修改密码时使用
     */
    @Override
    public boolean checkAdminPassword(Integer adminId, String rawPassword) {
        if (adminId == null || StringUtils.isEmpty(rawPassword)) {
            return false;
        }
        String hash = adminMapper.selectAdminPassById(adminId);
        return hash != null && passwordEncoder.matches(rawPassword, hash);
    }

    /**
     * 软删除员工并清理其角色关联。
     *
     * <p>保护规则：内置账号、当前登录账号、以及非系统管理员持有的系统管理员角色都不可删除。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean removeAdminByAdminId(Integer id) {
        if (id == null) {
            return false;
        }
        Integer currentAdminId = getCurrentAdminId();
        if (Integer.valueOf(BUILTIN_ADMIN_ID).equals(id)) {
            throw new BusinessException("ADMIN_BUILTIN_DELETE", "内置管理员账号不允许删除");
        }
        if (id.equals(currentAdminId)) {
            throw new BusinessException("ADMIN_SELF_DELETE", "不能删除当前登录账号");
        }
        if (currentAdminId != null && !currentIsBuiltinAdmin(currentAdminId) && targetHasBuiltinRole(id)) {
            throw new BusinessException("ADMIN_BUILTIN_MANAGE", "普通管理员不能操作系统管理员账号");
        }

        boolean deleted = adminMapper.deleteByAdminId(id);
        if (deleted) {
            roleMapper.deleteRoleByAdminId(id);
        }
        return deleted;
    }

    /***
     * 新增员工及角色关联。
     *
     * <p>只能分配自己已拥有的角色；系统管理员角色只有系统管理员本人可以分配。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAdminInfo(AddAdminVo adminVo) {
        Integer currentAdminId = getCurrentAdminId();
        validateAssignableRoles(adminVo.getRoles(), currentAdminId);
        adminMapper.insertAdminByAddAdminVo(adminVo);
        if (adminVo.getRoles() != null && adminVo.getRoles().length > 0) {
            adminMapper.insertAdminRoleAddByAddAdmin(adminVo);
        }
    }

    /****
     * 获取员工信息
     */
    @Override
    public AdminVo getAdmin(Integer adminId) {
        return adminMapper.selectAdminVo(adminId);
    }

    /***
     * 修改员工信息和角色信息。
     *
     * <p>安全边界：</p>
     * <ol>
     *   <li>不能修改自己的角色，防止自我提权；</li>
     *   <li>不能修改内置账号的角色；</li>
     *   <li>普通管理员不能操作系统管理员账号，也不能分配自己没有的角色；</li>
     *   <li>本人改密码必须提供原密码；普通管理员不能重置他人密码。</li>
     * </ol>
     * rolesChanged=false/null 时保持原角色不变，只有显式传 true 才重建角色关联。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putAdminByAdminVo(AddAdminVo adminVo) {
        if (adminVo == null || adminVo.getAdminId() == null) {
            throw new BusinessException("ADMIN_ID_REQUIRED", "员工编号不能为空");
        }
        Integer currentAdminId = getCurrentAdminId();
        Integer targetId = adminVo.getAdminId();
        boolean self = targetId.equals(currentAdminId);
        // 无 Web 登录上下文时视为内部调用，避免定时任务等可信调用被误判为越权
        boolean currentBuiltin = currentAdminId == null || currentIsBuiltinAdmin(currentAdminId);
        boolean rolesChanged = Boolean.TRUE.equals(adminVo.getRolesChanged());

        if (BUILTIN_ADMIN_ID == targetId && rolesChanged) {
            throw new BusinessException("ADMIN_BUILTIN_PROTECTED", "内置管理员账号的角色不允许修改");
        }
        if (rolesChanged) {
            if (self) {
                throw new BusinessException("ADMIN_SELF_ROLE", "不能修改当前登录账号的角色");
            }
            if (!currentBuiltin && targetHasBuiltinRole(targetId)) {
                throw new BusinessException("ADMIN_BUILTIN_TARGET", "只有系统管理员可以修改系统管理员的角色");
            }
            validateAssignableRoles(adminVo.getRoles(), currentAdminId);
        }

        boolean changePassword = !StringUtils.isEmpty(adminVo.getAdminPass());
        if (changePassword) {
            if (self) {
                if (StringUtils.isEmpty(adminVo.getOldPass())
                        || !checkAdminPassword(targetId, adminVo.getOldPass())) {
                    throw new BusinessException("ADMIN_OLD_PASSWORD", "原密码不正确");
                }
            } else if (!currentBuiltin) {
                throw new BusinessException("ADMIN_RESET_PASSWORD_DENIED", "只有系统管理员可以重置其他员工密码");
            }
        }

        boolean hasProfileChange = changePassword || !StringUtils.isEmpty(adminVo.getAdminNickname());
        if (hasProfileChange) {
            boolean updated = adminMapper.updateAdminByAddAdminVo(adminVo);
            if (!updated) {
                throw new BusinessException("ADMIN_UPDATE_FAILED", "修改失败，员工不存在或已被删除");
            }
        }

        if (rolesChanged) {
            adminMapper.deleteAdminRoleByAdminId(targetId);
            if (adminVo.getRoles() != null && adminVo.getRoles().length > 0) {
                adminMapper.insertAdminRoleAddByAddAdmin(adminVo);
            }
        }
    }

    /**
     * 校验待分配角色：普通管理员不能授予自己没有的角色，
     * 只有系统管理员可以分配内置系统管理员角色。
     */
    private void validateAssignableRoles(Integer[] roles, Integer currentAdminId) {
        if (roles == null || roles.length == 0) {
            return;
        }
        boolean currentBuiltin = currentAdminId == null || currentIsBuiltinAdmin(currentAdminId);
        Set<Integer> ownRoleIds = currentBuiltin ? Collections.<Integer>emptySet() : currentRoleIds(currentAdminId);
        for (Integer roleId : roles) {
            if (roleId == null) {
                throw new BusinessException("ROLE_ID_NULL", "角色编号不能为空");
            }
            if (Integer.valueOf(BUILTIN_ADMIN_ROLE_ID).equals(roleId) && !currentBuiltin) {
                throw new BusinessException("ROLE_BUILTIN_ASSIGN", "只有系统管理员可以分配系统管理员角色");
            }
            if (!currentBuiltin && !ownRoleIds.contains(roleId)) {
                throw new BusinessException("ROLE_ASSIGN_DENY", "不能授予自己没有的角色");
            }
        }
    }

    /**
     * 当前登录员工编号，未登录或匿名时返回 null
     */
    private Integer getCurrentAdminId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof AdminPO) {
            return ((AdminPO) principal).getAdminId();
        }
        return null;
    }

    private Set<Integer> currentRoleIds(Integer adminId) {
        List<RolePO> roles = roleMapper.selectRolePoListByAdminId(adminId);
        Set<Integer> ids = new HashSet<>();
        if (roles != null) {
            for (RolePO role : roles) {
                if (role != null && role.getRoleId() != null) {
                    ids.add(role.getRoleId());
                }
            }
        }
        return ids;
    }

    private boolean currentIsBuiltinAdmin(Integer adminId) {
        return adminId != null && currentRoleIds(adminId).contains(Integer.valueOf(BUILTIN_ADMIN_ROLE_ID));
    }

    private boolean targetHasBuiltinRole(Integer adminId) {
        return adminId != null && currentRoleIds(adminId).contains(Integer.valueOf(BUILTIN_ADMIN_ROLE_ID));
    }

    /***
     * 获取员工分页数据
     */
    @Override
    public PageResult<AdminPO> getAdminPageData(String keyWords, Integer page) {
        int count = adminMapper.selectAdminCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);

        List<AdminPO> adminList = adminMapper.selectAllAdmin(keyWords, offset, pageSize);
        return new PageResult<>(adminList, current, allPage, pageSize, keyWords);
    }
}
