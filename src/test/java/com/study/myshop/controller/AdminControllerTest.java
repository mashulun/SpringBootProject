package com.study.myshop.controller;

import com.study.myshop.po.AdminPO;
import com.study.myshop.service.IAdminService;
import com.study.myshop.service.IRoleService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.PageResult;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AdminController 路由与表单校验测试，不启动完整容器
 *
 * @author msl
 */
public class AdminControllerTest {

    private IAdminService adminService;
    private IRoleService roleService;
    private BCryptPasswordEncoder passwordEncoder;
    private OperateLogService operateLogService;
    private MockMvc mockMvc;

    @Before
    public void setUp() {
        adminService = mock(IAdminService.class);
        roleService = mock(IRoleService.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        operateLogService = mock(OperateLogService.class);

        AdminController controller = new AdminController();
        ReflectionTestUtils.setField(controller, "iAdminService", adminService);
        ReflectionTestUtils.setField(controller, "iRoleService", roleService);
        ReflectionTestUtils.setField(controller, "bCryptPasswordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(controller, "operateLogService", operateLogService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        SecurityContextHolder.clearContext();
    }

    @Test
    public void admin_shouldReturnListViewWithPageData() throws Exception {
        when(adminService.getAdminPageData(any(), any())).thenReturn(new PageResult<>());

        mockMvc.perform(get("/admin/admin").param("keyWords", "tom").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/admin"))
                .andExpect(model().attributeExists("pageData"));
    }

    @Test
    public void save_whenRequiredFieldMissing_shouldRedirectBackWithMessage() throws Exception {
        mockMvc.perform(post("/admin/save").param("adminName", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/add"))
                .andExpect(flash().attribute("message", "用户名、密码、昵称不能为空"));

        verify(adminService, never()).addAdminInfo(any());
    }

    @Test
    public void save_whenValid_shouldEncodePasswordAndRedirect() throws Exception {
        when(passwordEncoder.encode("123")).thenReturn("encoded");

        mockMvc.perform(post("/admin/save")
                        .param("adminName", "tom")
                        .param("adminPass", "123")
                        .param("adminNickname", "汤姆")
                        .param("roles", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/admin"));

        verify(passwordEncoder).encode("123");
        verify(adminService).addAdminInfo(any());
        verify(operateLogService).record(eq("员工管理"), eq("新增员工"), anyString());
    }

    @Test
    public void delete_whenDeletingCurrentUser_shouldBeRejected() throws Exception {
        AdminPO current = AdminPO.builder().adminId(1).adminName("admin").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(current, null, Collections.emptyList()));

        mockMvc.perform(get("/admin/delete").param("id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("message", "不能删除当前登录账号"));

        verify(adminService, never()).removeAdminByAdminId(anyInt());
    }

    @Test
    public void delete_whenOtherUser_shouldSucceedWithFlashMessage() throws Exception {
        when(adminService.removeAdminByAdminId(2)).thenReturn(true);

        mockMvc.perform(get("/admin/delete").param("id", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/admin"))
                .andExpect(flash().attribute("message", "删除成功!"));

        verify(adminService).removeAdminByAdminId(2);
        verify(operateLogService).record(eq("员工管理"), eq("删除员工"), anyString());
    }
}
