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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
     * 匿名可访问URL：登录页必须允许未登录访问，同时保留 Security 过滤器以生成 CSRF token。
     */
    private static final Set<String> ANONYMOUS_URLS = Collections.unmodifiableSet(
            new HashSet<>(Collections.singletonList("/admin/login")));

    /**
     * URL→角色映射缓存，避免每个请求都走 4 张表的 JOIN。
     * 60 秒自动过期，角色定义变更时由 RoleServiceImpl 主动清空。
     */
    private static final long CACHE_TTL_MS = 60_000L;
    private final Map<String, CacheEntry> roleCache = new ConcurrentHashMap<>();

    private static class CacheEntry {
        private final List<String> roleNames;
        private final long expireAt;

        private CacheEntry(List<String> roleNames, long expireAt) {
            this.roleNames = roleNames;
            this.expireAt = expireAt;
        }
    }

    /**
     * 角色/权限定义变更后调用，避免旧的 URL→角色映射继续生效。
     */
    public void clearCache() {
        roleCache.clear();
    }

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
        // 匿名可访问URL：登录页
        if (ANONYMOUS_URLS.contains(requestUrl)) {
            return SecurityConfig.createList("ROLE_PUBLIC");
        }
        // 白名单URL：登录即可访问
        if (PUBLIC_URLS.contains(requestUrl)) {
            return SecurityConfig.createList("ROLE_LOGIN");
        }
        // 先查缓存；命中且未过期时不再访问数据库
        long now = System.currentTimeMillis();
        CacheEntry cached = roleCache.get(requestUrl);
        if (cached != null && cached.expireAt > now) {
            return toAttributes(cached.roleNames);
        }

        // 查询该URL允许的角色
        List<RolePO> roleList = roleMapper.selectRoleListByOperateUrl(requestUrl);
        Set<String> uniqueRoles = new LinkedHashSet<>();
        if (!CollectionUtils.isEmpty(roleList)) {
            roleList.forEach(role -> uniqueRoles.add(role.getRoleName()));
        } else {
            // 未注册权限的URL一律拒绝，不再默认对登录用户放行
            uniqueRoles.add("ROLE_DENY");
        }
        List<String> roleNames = new ArrayList<>(uniqueRoles);
        roleCache.put(requestUrl, new CacheEntry(roleNames, now + CACHE_TTL_MS));
        return toAttributes(roleNames);
    }

    private Collection<ConfigAttribute> toAttributes(List<String> roleNames) {
        return SecurityConfig.createList(roleNames.toArray(new String[0]));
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
