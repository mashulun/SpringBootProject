package com.study.myshop.security.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 安全退出处理器。
 *
 * <p>Spring Security 的 LogoutFilter 清除 SecurityContext 和 session 后调用本处理器，
 * 记录退出日志并重定向到登录页。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-23 22:33
 */
@Component
public class LogOutSuccessHandler implements LogoutSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(LogOutSuccessHandler.class);

    /**
     * 退出成功回调。
     *
     * @param request        当前请求
     * @param response       用于重定向到登录页
     * @param authentication 退出前的认证信息，可能为 null
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                Authentication authentication) throws IOException, ServletException {
        if (authentication != null) {
            logger.info("用户退出: username={}", authentication.getName());
        }
        response.sendRedirect(request.getContextPath() + "/admin/login");
    }
}
