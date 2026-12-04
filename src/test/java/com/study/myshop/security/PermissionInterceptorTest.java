package com.study.myshop.security;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.access.ConfigAttribute;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.FilterInvocation;

import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

/**
 * 权限路径匹配回归测试：分页和检索参数不能影响URL权限判断
 *
 * @author msl
 */
@RunWith(MockitoJUnitRunner.class)
public class PermissionInterceptorTest {

    @Mock
    private RoleMapper roleMapper;

    @InjectMocks
    private PermissionInterceptor permissionInterceptor;

    @Test
    public void getAttributes_shouldIgnoreQueryString() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/role/admin");
        request.setQueryString("keyWords=%E7%BB%8F%E7%90%86&page=2");
        when(roleMapper.selectRoleListByOperateUrl("/role/admin"))
                .thenReturn(Collections.singletonList(new RolePO(1, "系统管理员")));

        Collection<ConfigAttribute> attributes = permissionInterceptor.getAttributes(invocation(request));

        assertEquals("系统管理员", attributes.iterator().next().getAttribute());
        verify(roleMapper).selectRoleListByOperateUrl("/role/admin");
    }

    @Test
    public void getAttributes_shouldRemoveContextPath() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/myshop/admin/admin");
        request.setContextPath("/myshop");
        request.setQueryString("page=1");
        when(roleMapper.selectRoleListByOperateUrl("/admin/admin"))
                .thenReturn(Collections.singletonList(new RolePO(1, "系统管理员")));

        Collection<ConfigAttribute> attributes = permissionInterceptor.getAttributes(invocation(request));

        assertEquals("系统管理员", attributes.iterator().next().getAttribute());
        verify(roleMapper).selectRoleListByOperateUrl("/admin/admin");
    }

    @Test
    public void getAttributes_whenUrlNotRegistered_shouldReturnDenyRole() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/role/not-registered");
        request.setQueryString("page=2");
        when(roleMapper.selectRoleListByOperateUrl("/role/not-registered"))
                .thenReturn(Collections.emptyList());

        Collection<ConfigAttribute> attributes = permissionInterceptor.getAttributes(invocation(request));

        assertEquals("ROLE_DENY", attributes.iterator().next().getAttribute());
    }

    @Test
    public void getAttributes_whenPublicUrlWithQueryString_shouldReturnLoginRole() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/index");
        request.setQueryString("page=2");

        Collection<ConfigAttribute> attributes = permissionInterceptor.getAttributes(invocation(request));

        assertEquals("ROLE_LOGIN", attributes.iterator().next().getAttribute());
        verifyZeroInteractions(roleMapper);
    }

    private FilterInvocation invocation(MockHttpServletRequest request) {
        return new FilterInvocation(request, new MockHttpServletResponse(), new MockFilterChain());
    }
}
