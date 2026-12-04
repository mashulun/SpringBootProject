package com.study.myshop.service;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.service.impl.RoleServiceImpl;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.PageResult;
import com.study.myshop.vo.PermissionVo;
import com.study.myshop.vo.RoleVo;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

    @Before
    public void setUp() {
        ReflectionTestUtils.setField(roleService, "pageSize", 3);
    }

    @Test
    public void getRoleList_shouldReturnAllRoles() {
        when(roleMapper.selectRoleList()).thenReturn(Arrays.asList(new RolePO(), new RolePO()));

        assertEquals(2, roleService.getRoleList().size());
        verify(roleMapper).selectRoleList();
    }

    @Test
    public void getRoleList_whenEmpty_shouldReturnEmptyList() {
        when(roleMapper.selectRoleList()).thenReturn(Collections.emptyList());

        assertTrue(roleService.getRoleList().isEmpty());
    }

    @Test
    public void getAdminRole_shouldReturnRolesForAdmin() {
        AdminRoleVo vo = new AdminRoleVo();
        when(roleMapper.selectAdminRoleVo(1)).thenReturn(Arrays.asList(vo));

        assertEquals(1, roleService.getAdminRole(1).size());
        verify(roleMapper).selectAdminRoleVo(1);
    }

    @Test
    public void getAdminRole_whenAdminHasNoRoles_shouldReturnEmpty() {
        when(roleMapper.selectAdminRoleVo(999)).thenReturn(Collections.emptyList());

        assertTrue(roleService.getAdminRole(999).isEmpty());
    }

    @Test
    public void getRolePageData_shouldCalculatePagesAndOffset() {
        when(roleMapper.selectRoleCount("经理")).thenReturn(7);
        when(roleMapper.selectRoleListByPage("经理", 3, 3)).thenReturn(Arrays.asList(new RolePO(), new RolePO()));

        PageResult<RolePO> result = roleService.getRolePageData("经理", 2);

        assertEquals(2, result.getPage());
        assertEquals(3, result.getAllPage());
        assertEquals(3, result.getPageSize());
        assertEquals("经理", result.getKeyWords());
        assertEquals(2, result.getList().size());
        verify(roleMapper).selectRoleListByPage("经理", 3, 3);
    }

    @Test
    public void getRolePageData_whenPageTooLarge_shouldClampToFirstPage() {
        when(roleMapper.selectRoleCount(null)).thenReturn(2);
        when(roleMapper.selectRoleListByPage(null, 0, 3)).thenReturn(Collections.singletonList(new RolePO()));

        PageResult<RolePO> result = roleService.getRolePageData(null, 99);

        assertEquals(1, result.getPage());
        assertEquals(1, result.getAllPage());
        verify(roleMapper).selectRoleListByPage(null, 0, 3);
    }

    @Test
    public void getRole_shouldBuildPermissionTreeWithCheckedFlag() {
        RolePO role = new RolePO(5, "测试角色");
        PermissionVo parent = new PermissionVo(1, "人事管理", null, 1, new ArrayList<>());
        PermissionVo child = new PermissionVo(7, "员工管理", 1, null, new ArrayList<>());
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
    public void addRoleInfo_shouldNormalizeParentPermissionAndInsert() {
        AddRoleVo roleVo = new AddRoleVo(null, "新角色", new Integer[]{7});
        PermissionVo parent = new PermissionVo(1, "人事管理", null, null, new ArrayList<>());
        PermissionVo child = new PermissionVo(7, "员工管理", 1, null, new ArrayList<>());
        when(roleMapper.selectPermissionVoList(null)).thenReturn(Arrays.asList(parent, child));
        doAnswer(invocation -> {
            AddRoleVo argument = invocation.getArgument(0);
            argument.setRoleId(10);
            return null;
        }).when(roleMapper).insertRole(any(AddRoleVo.class));

        roleService.addRoleInfo(roleVo);

        ArgumentCaptor<AddRoleVo> captor = ArgumentCaptor.forClass(AddRoleVo.class);
        InOrder inOrder = inOrder(roleMapper);
        inOrder.verify(roleMapper).insertRole(roleVo);
        inOrder.verify(roleMapper).insertRolePermission(captor.capture());
        assertEquals(Integer.valueOf(10), roleVo.getRoleId());
        assertArrayEquals(new Integer[]{7, 1}, captor.getValue().getPermissions());
    }

    @Test
    public void putRoleByRoleVo_shouldReplacePermissions() {
        AddRoleVo roleVo = new AddRoleVo(5, "改名角色", new Integer[]{7});
        when(roleMapper.updateRoleByRoleVo(roleVo)).thenReturn(true);
        when(roleMapper.selectPermissionVoList(null)).thenReturn(Collections.emptyList());

        roleService.putRoleByRoleVo(roleVo);

        InOrder inOrder = inOrder(roleMapper);
        inOrder.verify(roleMapper).updateRoleByRoleVo(roleVo);
        inOrder.verify(roleMapper).deleteRolePermissionByRoleId(5);
        inOrder.verify(roleMapper).insertRolePermission(roleVo);
    }

    @Test
    public void removeRoleByRoleId_shouldDeleteAssociationsBeforeRole() {
        when(roleMapper.selectAdminCountByRoleId(5)).thenReturn(0);
        when(roleMapper.deleteRoleById(5)).thenReturn(true);

        assertTrue(roleService.removeRoleByRoleId(5));

        InOrder inOrder = inOrder(roleMapper);
        inOrder.verify(roleMapper).selectAdminCountByRoleId(5);
        inOrder.verify(roleMapper).deleteAdminRoleByRoleId(5);
        inOrder.verify(roleMapper).deleteRolePermissionByRoleId(5);
        inOrder.verify(roleMapper).deleteRoleById(5);
    }

    @Test
    public void removeRoleByRoleId_whenBuiltinRole_shouldThrow() {
        try {
            roleService.removeRoleByRoleId(1);
            fail("内置角色应禁止删除");
        } catch (IllegalStateException e) {
            assertEquals("系统内置角色不允许删除", e.getMessage());
        }
        verify(roleMapper, never()).deleteRoleById(anyInt());
    }

    @Test
    public void removeRoleByRoleId_whenRoleHasAdmins_shouldThrow() {
        when(roleMapper.selectAdminCountByRoleId(5)).thenReturn(2);

        try {
            roleService.removeRoleByRoleId(5);
            fail("仍有员工关联的角色应禁止删除");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("仍有 2 名员工"));
        }
        verify(roleMapper, never()).deleteRoleById(anyInt());
    }
}
