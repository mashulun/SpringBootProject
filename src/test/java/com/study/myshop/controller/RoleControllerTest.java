package com.study.myshop.controller;

import com.study.myshop.service.IRoleService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.PageResult;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * RoleController 路由与表单校验测试，不启动完整容器
 *
 * @author msl
 */
public class RoleControllerTest {

    private IRoleService roleService;
    private OperateLogService operateLogService;
    private MockMvc mockMvc;

    @Before
    public void setUp() {
        roleService = mock(IRoleService.class);
        operateLogService = mock(OperateLogService.class);

        RoleController controller = new RoleController();
        ReflectionTestUtils.setField(controller, "iRoleService", roleService);
        ReflectionTestUtils.setField(controller, "operateLogService", operateLogService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    public void admin_shouldReturnListViewWithPageData() throws Exception {
        when(roleService.getRolePageData(any(), any())).thenReturn(new PageResult<>());

        mockMvc.perform(get("/role/admin").param("keyWords", "经理").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("role/admin"))
                .andExpect(model().attributeExists("pageData"));
    }

    @Test
    public void save_whenRoleNameMissing_shouldRedirectBackWithMessage() throws Exception {
        mockMvc.perform(post("/role/save").param("roleName", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/role/add"))
                .andExpect(flash().attribute("message", "角色名称不能为空"));

        verify(roleService, never()).addRoleInfo(any());
    }

    @Test
    public void save_whenValid_shouldRedirectAndLog() throws Exception {
        mockMvc.perform(post("/role/save")
                        .param("roleName", "测试角色")
                        .param("permissions", "1", "7"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/role/admin"))
                .andExpect(flash().attribute("message", "添加成功"));

        verify(roleService).addRoleInfo(any());
        verify(operateLogService).record(eq("角色管理"), eq("新增角色"), anyString());
    }

    @Test
    public void delete_whenServiceRejects_shouldShowFlashMessage() throws Exception {
        when(roleService.removeRoleByRoleId(1)).thenThrow(new IllegalStateException("系统内置角色不允许删除"));

        mockMvc.perform(get("/role/delete").param("id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/role/admin"))
                .andExpect(flash().attribute("message", "系统内置角色不允许删除"));
    }

    @Test
    public void alter_whenRoleIdMissing_shouldRedirectWithMessage() throws Exception {
        mockMvc.perform(post("/role/alter").param("roleName", "测试"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/role/admin"))
                .andExpect(flash().attribute("message", "角色编号和名称不能为空"));

        verify(roleService, never()).putRoleByRoleVo(any());
    }
}
