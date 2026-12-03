package com.study.myshop.service;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.service.impl.RoleServiceImpl;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.PermissionVo;
import com.study.myshop.vo.RoleVo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * RoleServiceImpl 单元测试（Mockito，不依赖数据库）
 *
 * @author msl
 */
@RunWith(MockitoJUnitRunner.class)
public class RoleServiceTest {

    @Mock
    private RoleMapper roleMapper;

    @InjectMocks
    private RoleServiceImpl roleService;

    @Test
    public void getRoleList_shouldReturnAllRoles() {
        RolePO role1 = new RolePO();
        RolePO role2 = new RolePO();
        when(roleMapper.selectRoleList()).thenReturn(Arrays.asList(role1, role2));

        List<RolePO> result = roleService.getRoleList();

        assertEquals(2, result.size());
        verify(roleMapper).selectRoleList();
    }

    @Test
    public void getRoleList_whenEmpty_shouldReturnEmptyList() {
        when(roleMapper.selectRoleList()).thenReturn(Collections.emptyList());

        List<RolePO> result = roleService.getRoleList();

        assertTrue(result.isEmpty());
    }

    @Test
    public void getAdminRole_shouldReturnRolesForAdmin() {
        AdminRoleVo vo = new AdminRoleVo();
        when(roleMapper.selectAdminRoleVo(1)).thenReturn(Arrays.asList(vo));

        List<AdminRoleVo> result = roleService.getAdminRole(1);

        assertEquals(1, result.size());
        verify(roleMapper).selectAdminRoleVo(1);
    }

    @Test
    public void getAdminRole_whenAdminHasNoRoles_shouldReturnEmpty() {
        when(roleMapper.selectAdminRoleVo(999)).thenReturn(Collections.emptyList());

        List<AdminRoleVo> result = roleService.getAdminRole(999);

        assertTrue(result.isEmpty());
    }

    @Test
    public void getRolePageData_shouldCalculatePagesAndOffset() {
        when(roleMapper.selectRoleCount("经理")).thenReturn(7);
        when(roleMapper.selectRoleListByPage("经理", 3, 3)).thenReturn(Arrays.asList(new RolePO(), new RolePO()));

        Map<String, Object> result = roleService.getRolePageData("经理", 2);

        assertEquals(2, result.get("page"));
        assertEquals(3, result.get("allPage"));
        assertEquals("经理", result.get("keyWords"));
        assertEquals(2, ((List<?>) result.get("roleList")).size());
        verify(roleMapper).selectRoleListByPage("经理", 3, 3);
    }

    @Test
    public void getRolePageData_whenPageTooLarge_shouldClampToFirstPage() {
        when(roleMapper.selectRoleCount(null)).thenReturn(2);
        when(roleMapper.selectRoleListByPage(null, 0, 3)).thenReturn(Collections.singletonList(new RolePO()));

        Map<String, Object> result = roleService.getRolePageData(null, 99);

        assertEquals(1, result.get("page"));
        assertEquals(1, result.get("allPage"));
        verify(roleMapper).selectRoleListByPage(null, 0, 3);
    }

    @Test
    public void getRole_shouldBuildPermissionTreeWithCheckedFlag() {
        RolePO role = new RolePO(5, "测试角色");
        PermissionVo parent = new PermissionVo(1, "人事管理", null, 1, new java.util.ArrayList<>());
        PermissionVo child = new PermissionVo(7, "员工管理", 1, null, new java.util.ArrayList<>());
        when(roleMapper.selectRoleById(5)).thenReturn(role);
        when(roleMapper.selectPermissionVoList(5)).thenReturn(Arrays.asList(parent, child));

        RoleVo result = roleService.getRole(5);

        assertEquals(Integer.valueOf(5), result.getRoleId());
        assertEquals("测试角色", result.getRoleName());
        assertEquals(1, result.getPermissionList().size());
        assertEquals(1, result.getPermissionList().get(0).getChildren().size());
        assertEquals(Integer.valueOf(7), result.getPermissionList().get(0).getChildren().get(0).getPermissionId());
    }

    @Test
    public void addRoleInfo_shouldInsertRoleAndThenPermissions() {
        AddRoleVo roleVo = new AddRoleVo(null, "新角色", new Integer[]{1, 7});
        doAnswer(invocation -> {
            AddRoleVo argument = invocation.getArgument(0);
            argument.setRoleId(10);
            return null;
        }).when(roleMapper).insertRole(any(AddRoleVo.class));

        roleService.addRoleInfo(roleVo);

        InOrder inOrder = inOrder(roleMapper);
        inOrder.verify(roleMapper).insertRole(roleVo);
        inOrder.verify(roleMapper).insertRolePermission(roleVo);
        assertEquals(Integer.valueOf(10), roleVo.getRoleId());
    }

    @Test
    public void putRoleByRoleVo_shouldReplacePermissions() {
        AddRoleVo roleVo = new AddRoleVo(5, "改名角色", new Integer[]{7});
        when(roleMapper.updateRoleByRoleVo(roleVo)).thenReturn(true);

        roleService.putRoleByRoleVo(roleVo);

        InOrder inOrder = inOrder(roleMapper);
        inOrder.verify(roleMapper).updateRoleByRoleVo(roleVo);
        inOrder.verify(roleMapper).deleteRolePermissionByRoleId(5);
        inOrder.verify(roleMapper).insertRolePermission(roleVo);
    }

    @Test
    public void removeRoleByRoleId_shouldDeleteAssociationsBeforeRole() {
        when(roleMapper.deleteRoleById(5)).thenReturn(true);

        Boolean result = roleService.removeRoleByRoleId(5);

        assertTrue(result);
        InOrder inOrder = inOrder(roleMapper);
        inOrder.verify(roleMapper).deleteAdminRoleByRoleId(5);
        inOrder.verify(roleMapper).deleteRolePermissionByRoleId(5);
        inOrder.verify(roleMapper).deleteRoleById(5);
    }
}
