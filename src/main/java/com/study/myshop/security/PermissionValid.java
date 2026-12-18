package com.study.myshop.security;

import org.springframework.security.access.AccessDecisionManager;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.ConfigAttribute;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.FilterInvocation;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * 访问决策器：判断当前用户能否访问当前 URL。
 *
 * <p>与 PermissionInterceptor 配合使用：Interceptor 负责从数据库取出“这个 URL 允许哪些角色”，
 * 本类负责拿这些角色和当前登录用户的 GrantedAuthority 做比对。</p>
 *
 * <p>特殊规则：ROLE_PUBLIC 表示匿名可访问；ROLE_LOGIN 表示白名单 URL，只要不是匿名即放行；
 * ROLE_DENY 永远不会匹配任何用户角色，因此未注册权限的 URL 会被拒绝。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-23 21:32
 */
@Component
public class PermissionValid implements AccessDecisionManager {
    /**
     * 认证成功 or 认证失败
     *
     * @param authentication 当前登录用户
     * @param o              请求对象
     * @param collection     当前URL对象的角色列表
     * @throws AccessDeniedException               AccessDeniedException
     * @throws InsufficientAuthenticationException InsufficientAuthenticationException
     */
    @Override
    public void decide(Authentication authentication, Object o, Collection<ConfigAttribute> collection) throws AccessDeniedException, InsufficientAuthenticationException {
        if (authentication == null) {
            throw new AccessDeniedException("权限认证失败!");
        }
        //角色列表
        for (ConfigAttribute attribute : collection) {
            String grantName = attribute.getAttribute();
            // 匿名可访问URL（登录页），无需登录
            if ("ROLE_PUBLIC".equals(grantName)) {
                return;
            }
            //判断 是否有默认授权(公共资源)
            if ("ROLE_LOGIN".equals(grantName)) {
                //判断用户是否登录
                if (authentication instanceof AnonymousAuthenticationToken){
                    throw  new BadCredentialsException("请先登录!");
                }else {
                    //登录了,可以访问公共资源
                    return;
                }
            }
            //获取 当前用户角色列表
            Collection<? extends GrantedAuthority> roleList = authentication.getAuthorities();
            //迭代遍历 当前用户的角色列表
            for(GrantedAuthority role : roleList){
                //判断 当前提取出的角色 是否就是 授权的角色
                if(grantName.equals(role.getAuthority())){
                    return;
                }
            }
        }
        // 走到这里说明：要么 URL 未注册权限（ROLE_DENY），要么用户角色都不在允许列表。
        // 统一抛 AccessDeniedException，由 PermissionErrorHandler 转成 403 页面。
        throw new AccessDeniedException("权限认证失败!");
    }

    /**
     * @param configAttribute
     * @return
     */
    @Override
    public boolean supports(ConfigAttribute configAttribute) {
        return configAttribute != null;
    }

    /**
     * 声明本决策器只处理 Web 请求
     */
    @Override
    public boolean supports(Class<?> aClass) {
        return FilterInvocation.class.isAssignableFrom(aClass);
    }
}
