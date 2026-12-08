package com.study.myshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 错误页面控制器。
 *
 * <p>/error/** 已在 SecurityConfig 的 WebSecurity.ignoring() 中排除，
 * 因此无需登录即可访问，避免“权限不足跳错误页又要求登录”的死循环。</p>
 *
 * @author msl
 * @version 1.0
 */
@Controller
@RequestMapping("/error")
public class ErrorPageController {

    /**
     * 兼容历史路径 /error/permissionError。
     *
     * @param model 页面模型
     * @return 403 模板
     */
    @RequestMapping("/permissionError")
    public String permissionError(Model model) {
        model.addAttribute("message", "权限不足，请联系管理员分配权限");
        return "error/403";
    }

    /**
     * 403 权限不足页面。
     *
     * @param model 页面模型
     * @return 403 模板
     */
    @RequestMapping("/403")
    public String forbidden(Model model) {
        model.addAttribute("message", "权限不足，请联系管理员分配权限");
        return "error/403";
    }

    /**
     * 500 系统错误页面。
     *
     * @param model 页面模型
     * @return 500 模板
     */
    @RequestMapping("/500")
    public String serverError(Model model) {
        model.addAttribute("message", "系统繁忙，请稍后重试或联系管理员");
        return "error/500";
    }
}
