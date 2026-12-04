package com.study.myshop;

import com.study.myshop.po.AdminPO;
import com.study.myshop.po.RolePO;
import com.study.myshop.vo.AdminInfoVo;
import com.study.myshop.vo.AdminRoleVo;
import com.study.myshop.vo.AdminVo;
import com.study.myshop.vo.PageResult;
import com.study.myshop.vo.PermissionVo;
import com.study.myshop.vo.RoleVo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * 模板渲染冒烟测试：验证布局fragment、递归权限树、分页表达式可正常解析
 *
 * @author msl
 */
public class TemplateRenderTest {

    private TemplateEngine templateEngine;
    private WebContext context;

    @Before
    public void setUp() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("adminInfo", new AdminInfoVo("tester", Arrays.asList("系统管理员")));
        session.setAttribute("menuVo", Collections.emptyList());
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();
        context = new WebContext(request, response, new MockServletContext(), Locale.CHINA);

        context.setVariable("message", "操作成功");

        PageResult<AdminPO> adminPage = new PageResult<>(
                Collections.singletonList(new AdminPO(1, "admin", null, "管理员", 1, new ArrayList<>())),
                1, 1, 3, null);
        context.setVariable("pageData", adminPage);
        context.setVariable("roleList", Arrays.asList(new RolePO(1, "系统管理员"), new RolePO(2, "IT管理员")));
        context.setVariable("adminVo", new AdminVo(1, "admin", "管理员",
                Arrays.asList(new AdminRoleVo(1, "系统管理员", 1))));

        PermissionVo parent = new PermissionVo(1, "人事管理", null, 1, new ArrayList<>());
        PermissionVo child = new PermissionVo(7, "员工管理", 1, null, new ArrayList<>());
        parent.getChildren().add(child);
        List<PermissionVo> permissionTree = Collections.singletonList(parent);
        context.setVariable("permissionList", permissionTree);
        context.setVariable("roleVo", new RoleVo(5, "测试角色", permissionTree));
    }

    @Test
    public void adminListTemplate_shouldRender() {
        String html = templateEngine.process("admin/admin", context);
        assertTrue(html.contains("员工列表"));
        assertTrue(html.contains("操作成功"));
    }

    @Test
    public void adminAddTemplate_shouldRender() {
        String html = templateEngine.process("admin/add", context);
        assertTrue(html.contains("添加员工"));
        assertTrue(html.contains("系统管理员"));
    }

    @Test
    public void adminUpdateTemplate_shouldRender() {
        String html = templateEngine.process("admin/update", context);
        assertTrue(html.contains("修改员工"));
    }

    @Test
    public void roleListTemplate_shouldRender() {
        PageResult<RolePO> rolePage = new PageResult<>(
                Collections.singletonList(new RolePO(5, "测试角色")), 1, 1, 3, null);
        context.setVariable("pageData", rolePage);

        String html = templateEngine.process("role/admin", context);
        assertTrue(html.contains("角色列表"));
        assertTrue(html.contains("测试角色"));
    }

    @Test
    public void roleAddTemplate_shouldRenderRecursivePermissionTree() {
        String html = templateEngine.process("role/add", context);
        assertTrue(html.contains("权限分配"));
        assertTrue(html.contains("人事管理"));
        assertTrue(html.contains("员工管理"));
    }

    @Test
    public void roleUpdateTemplate_shouldRenderCheckedPermission() {
        String html = templateEngine.process("role/update", context);
        assertTrue(html.contains("修改角色"));
        assertTrue(html.contains("checked"));
    }
}
