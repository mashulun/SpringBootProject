package com.study.myshop.security.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录失败处理器。
 *
 * <p>按 AuthenticationException 的具体类型把 technical 异常翻译成用户能看懂的中文提示，
 * 暂存到 session 后重定向到登录页；登录页 Controller 读取后立即清除。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-23 22:28
 */
@Component
public class LoginErrorHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(LoginErrorHandler.class);

    /**
     * 认证失败回调。
     *
     * @param request  当前请求，用于读取用户名参数并写 session
     * @param response 用于重定向到登录页
     * @param e        认证异常，决定提示文案
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException e) throws IOException, ServletException {
        String message;
        if (e instanceof UsernameNotFoundException) {
            message = "账号不存在!";
        } else if (e instanceof DisabledException) {
            message = "账号已停用，请联系管理员!";
        } else if (e instanceof BadCredentialsException) {
            message = "用户名或密码错误!";
        } else {
            message = "登录失败，请稍后重试!";
        }
        logger.warn("登录失败: username={}, reason={}", request.getParameter("username"), e.getMessage());
        request.getSession().setAttribute("loginError", message);
        response.sendRedirect(request.getContextPath() + "/admin/login?error=1");
    }
}
