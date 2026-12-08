package com.study.myshop.security.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 权限认证失败处理器。
 *
 * <p>Spring Security 过滤器链中抛出的 AccessDeniedException 统一由本类处理，
 * 记录 warn 日志后跳转到 /error/403 页面（该路径已在 WebSecurity 中排除）。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-23 22:36
 */
@Component
public class PermissionErrorHandler implements AccessDeniedHandler {

    private static final Logger logger = LoggerFactory.getLogger(PermissionErrorHandler.class);

    /**
     * 权限拒绝回调。
     *
     * @param request  当前请求，用于记录被拒绝的 URL
     * @param response 用于重定向到 403 页面
     * @param e        权限异常
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException e) throws IOException, ServletException {
        logger.warn("权限不足: url={}, reason={}", request.getRequestURI(), e.getMessage());
        response.sendRedirect(request.getContextPath() + "/error/403");
    }
}
