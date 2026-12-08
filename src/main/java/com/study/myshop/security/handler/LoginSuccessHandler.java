package com.study.myshop.security.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录成功处理器。
 *
 * <p>认证成功后清理登录失败提示，记录 info 日志，并重定向到首页。
 * 首页 IndexController 会据当前用户名查菜单和昵称写入 session。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-23 22:30
 */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(LoginSuccessHandler.class);

    /**
     * 认证成功回调。
     *
     * @param request        当前请求
     * @param response       用于重定向到首页
     * @param authentication 认证成功后的 Authentication，principal 为 AdminPO
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        logger.info("登录成功: username={}", authentication.getName());
        request.getSession().removeAttribute("loginError");
        response.sendRedirect(request.getContextPath() + "/");
    }
}
