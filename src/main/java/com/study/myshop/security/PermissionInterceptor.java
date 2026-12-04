package com.study.myshop.security;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import org.springframework.security.access.ConfigAttribute;
import org.springframework.security.access.SecurityConfig;
import org.springframework.security.web.FilterInvocation;
import org.springframework.security.web.access.intercept.FilterInvocationSecurityMetadataSource;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 权限,拦截之后访问当前路径有哪些角色
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-23 21:31
 */
@Component
public class PermissionInterceptor implements FilterInvocationSecurityMetadataSource {

    @Resource
    private RoleMapper roleMapper;

    /**
     * 明确的公共URL白名单：只对这些URL保留"登录即可访问"规则。
     * 不在白名单且未注册权限的URL一律拒绝，防止新增接口静默放行。
     */
    private static final Set<String> PUBLIC_URLS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("/", "/index", "/admin/doLogin", "/admin/logout", "/error")));

    /**
     * 获取权限
     *
     * @param o Object
     * @return Collection
     * @throws IllegalArgumentException IllegalArgumentException
     */
    @Override
    public Collection<ConfigAttribute> getAttributes(Object o) throws IllegalArgumentException {
        // 只使用请求路径做权限匹配，去掉 query string 和 contextPath。
        // FilterInvocation.getRequestUrl() 会返回 /role/admin?page=2，
        // 而数据库 operate.operate_url 只登记 /role/admin，带查询参数会查不到权限。
        FilterInvocation invocation = (FilterInvocation) o;
        HttpServletRequest request = invocation.getRequest();
        String requestUrl = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty()
                && requestUrl.startsWith(contextPath)) {
            requestUrl = requestUrl.substring(contextPath.length());
        }
        // 白名单URL：登录即可访问
        if (PUBLIC_URLS.contains(requestUrl)) {
            return SecurityConfig.createList("ROLE_LOGIN");
        }
        // 查询该URL允许的角色
        List<RolePO> roleList = roleMapper.selectRoleListByOperateUrl(requestUrl);
        if (!CollectionUtils.isEmpty(roleList)) {
            Set<String> uniqueRoles = new LinkedHashSet<>();
            roleList.forEach(role -> uniqueRoles.add(role.getRoleName()));
            return SecurityConfig.createList(uniqueRoles.toArray(new String[0]));
        }
        // 未注册权限的URL一律拒绝，不再默认对登录用户放行
        return SecurityConfig.createList("ROLE_DENY");
    }

    /**
     * 获取集合  配置文件的参数
     *
     * @return Collection
     */
    @Override
    public Collection<ConfigAttribute> getAllConfigAttributes() {
        return null;
    }

    /**
     * 如果没有授权,提供一个默认的角色
     *
     * @param aClass 类
     * @return boolean
     */
    @Override
    public boolean supports(Class<?> aClass) {
        return FilterInvocation.class.isAssignableFrom(aClass);
    }
}
