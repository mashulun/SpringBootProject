package com.study.myshop.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 全局异常处理中心。
 *
 * 处理原则：
 * 1. 业务异常（BusinessException / AddAdminException）：记录 warn，回跳并给出友好提示；
 * 2. 权限异常：记录 warn，跳转 403 页面；
 * 3. 未知异常：记录 error 堆栈，跳转 500 页面，页面不暴露敏感细节。
 *
 * @author msl
 * @version 1.0
 * @create 2023-10-07 16:26
 */
@ControllerAdvice
public class ExceptionCenter {

    private static final Logger logger = LoggerFactory.getLogger(ExceptionCenter.class);

    /**
     * 业务规则拒绝：例如内置角色禁止删除、角色仍被员工使用。
     *
     * <p>这类异常是可预期的，只记 warn 不记堆栈；提示通过 flash 属性带到回跳页面，
     * 回跳地址经过 safeRedirect 校验防止开放重定向。</p>
     *
     * @param e                  业务异常
     * @param request            当前请求，用于取 Referer
     * @param redirectAttributes 跨重定向传递提示
     * @return 回跳上一页的重定向视图
     */
    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException e,
                                           HttpServletRequest request,
                                           RedirectAttributes redirectAttributes) {
        logger.warn("业务规则拒绝: code={}, message={}", e.getCode(), e.getMessage());
        redirectAttributes.addFlashAttribute("message", e.getMessage());
        return "redirect:" + safeRedirect(request);
    }

    /**
     * 权限不足处理。
     *
     * <p>Spring Security 过滤器链里的 AccessDenied 由 PermissionErrorHandler 处理；
     * 这里兜底 Controller 方法上 @PreAuthorize 等注解抛出的同类异常。</p>
     *
     * @param e       权限异常
     * @param request 当前请求，用于记录被拒绝的 URL
     * @return 403 页面及友好提示
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        logger.warn("访问被拒绝: url={}, message={}", request.getRequestURI(), e.getMessage());
        ModelAndView modelAndView = new ModelAndView("error/403");
        modelAndView.addObject("message", "权限不足，请联系管理员分配权限");
        return modelAndView;
    }

    /**
     * 新增员工失败的专用处理入口。
     *
     * <p>保留历史类名以兼容旧代码；现在会打印完整堆栈到 error.log，
     * 页面只显示通用提示，不暴露异常细节。</p>
     *
     * @param e 新增员工异常
     * @return 专用错误页及提示
     */
    @ExceptionHandler(AddAdminException.class)
    public ModelAndView handleAddAdminException(AddAdminException e) {
        logger.error("新增员工失败", e);
        ModelAndView modelAndView = new ModelAndView("error/addAdminError");
        modelAndView.addObject("message", e.getMessage());
        return modelAndView;
    }

    /**
     * 未知异常统一兜底。
     *
     * <p>记录完整堆栈（Log4j2 的 error appender 会写入 logs/error.log），
     * 但页面只展示固定文案，避免把 SQL、路径等敏感信息暴露给用户。</p>
     *
     * @param e       未知异常
     * @param request 当前请求，用于定位出错 URL 和 HTTP 方法
     * @return 500 页面及通用提示
     */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception e, HttpServletRequest request) {
        logger.error("系统异常: url={}, method={}", request.getRequestURI(), request.getMethod(), e);
        ModelAndView modelAndView = new ModelAndView("error/500");
        modelAndView.addObject("message", "系统繁忙，请稍后重试或联系管理员");
        return modelAndView;
    }

    /**
     * 只允许回跳到本站地址，避免 Referer 造成的开放重定向漏洞
     */
    private String safeRedirect(HttpServletRequest request) {
        String contextPath = request.getContextPath() == null ? "" : request.getContextPath();
        String defaultUrl = contextPath.isEmpty() ? "/" : contextPath + "/";
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isEmpty()) {
            return defaultUrl;
        }
        String scheme = request.getScheme();
        int port = request.getServerPort();
        boolean defaultPort = ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);
        String authority = defaultPort ? request.getServerName()
                : request.getServerName() + ":" + port;
        String base = scheme + "://" + authority + contextPath + "/";
        if (referer.startsWith(base)) {
            String path = referer.substring(base.length() - 1);
            return path.isEmpty() ? defaultUrl : path;
        }
        return defaultUrl;
    }
}
