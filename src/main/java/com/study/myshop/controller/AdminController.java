package com.study.myshop.controller;

import com.study.myshop.po.AdminPO;
import com.study.myshop.po.RolePO;
import com.study.myshop.service.IAdminService;
import com.study.myshop.service.IRoleService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.AddAdminVo;
import com.study.myshop.vo.AdminVo;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.List;

/**
 * 员工管理 Web 层控制器。
 *
 * <p>职责边界：只负责接收请求参数、做基础表单校验、调用 Service、写操作日志、
 * 通过 RedirectAttributes 传递一次性提示，然后重定向到列表页，不承载任何业务逻辑。</p>
 *
 * <p>所有 @RequestMapping 对应的 URL 都必须在数据库 operate/permission_operate 中注册，
 * 否则会被 PermissionInterceptor 判定为 ROLE_DENY。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-09-20 22:10
 */
@Controller
@RequestMapping(value = "/admin")
public class AdminController {

    @Autowired
    private IAdminService iAdminService;

    @Autowired
    private IRoleService iRoleService;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private OperateLogService operateLogService;

    /**
     * 打开登录页。
     *
     * <p>真正的认证不在本方法完成，而是由 Spring Security 的 UsernamePasswordAuthenticationFilter
     * 拦截 /admin/doLogin 完成。这里只负责把 LoginErrorHandler 暂存到 session 的失败原因
     * 取出并放入 Model，供页面回显；取出后立即删除，避免刷新页面重复显示。</p>
     *
     * @param model   页面模型
     * @param session 当前会话
     * @return 登录页模板
     */
    @RequestMapping(value = "/login")
    public String login(Model model, HttpSession session) {
        model.addAttribute("news", "我的项目诞生了!");
        Object loginError = session.getAttribute("loginError");
        if (loginError != null) {
            model.addAttribute("loginError", loginError);
            session.removeAttribute("loginError");
        }
        return "admin/login";
    }

    /**
     * 登录提交入口，返回 null 由 Security 过滤器接管
     */
    @RequestMapping(value = "/doLogin")
    public String doLogin(String username, String password) {
        return null;
    }

    /**
     * 员工列表页：按关键字检索并分页。
     *
     * <p>Controller 不自己算分页，只把关键词和页码交给 Service，
     * 再把统一的 PageResult 整体放入 Model，模板用 pageData.list/page/allPage 渲染。</p>
     *
     * @param keyWords 用户名或昵称关键字，可为空
     * @param page     当前页码，可为空（Service 会修正为 1）
     * @param model    页面模型
     * @return 员工列表模板
     */
    @RequestMapping(value = "/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<AdminPO> pageData = iAdminService.getAdminPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "admin/admin";
    }

    /**
     * 打开新增员工页面，同时查询全部角色供页面勾选。
     *
     * @param model 页面模型
     * @return 新增员工模板
     */
    @RequestMapping("/add")
    public String add(Model model) {
        List<RolePO> roleList = iRoleService.getRoleList();
        model.addAttribute("roleList", roleList);
        return "admin/add";
    }

    /**
     * 新增员工执行。
     *
     * <p>校验失败时用 flash 属性回传错误提示并回到表单页；校验通过后
     * 先 BCrypt 加密明文密码再落库，最后记录操作日志。明文密码不会进入数据库。</p>
     *
     * @param adminVo             表单数据，包含角色编号数组
     * @param redirectAttributes  用于跨重定向传递一次性提示
     * @return 重定向到员工列表或表单页
     */
    @PostMapping(value = "/save")
    public String save(@Valid AddAdminVo adminVo, BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("message", "用户名、密码、昵称不能为空");
            return "redirect:/admin/add";
        }
        if (StringUtils.isEmpty(adminVo.getAdminName())
                || StringUtils.isEmpty(adminVo.getAdminPass())
                || StringUtils.isEmpty(adminVo.getAdminNickname())) {
            redirectAttributes.addFlashAttribute("message", "用户名、密码、昵称不能为空");
            return "redirect:/admin/add";
        }
        if (adminVo.getRoles() == null || adminVo.getRoles().length == 0) {
            redirectAttributes.addFlashAttribute("message", "请至少选择一个角色");
            return "redirect:/admin/add";
        }

        adminVo.setAdminPass(bCryptPasswordEncoder.encode(adminVo.getAdminPass()));
        iAdminService.addAdminInfo(adminVo);
        operateLogService.record("员工管理", "新增员工", "用户名=" + adminVo.getAdminName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/admin/admin";
    }

    /**
     * 软删除员工。
     *
     * <p>安全约束：不允许删除当前登录账号，否则会导致自己把自己踢出系统。
     * 判断是否当前用户时从 SecurityContext 的 principal 中取 AdminPO 编号。</p>
     *
     * @param id                  待删除员工编号
     * @param redirectAttributes  用于跨重定向传递删除结果
     * @return 重定向到员工列表
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Integer currentAdminId = getCurrentAdminId();
        if (currentAdminId != null && currentAdminId.equals(id)) {
            redirectAttributes.addFlashAttribute("message", "不能删除当前登录账号");
            return "redirect:/admin/admin";
        }

        Boolean removed = iAdminService.removeAdminByAdminId(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("员工管理", "删除员工", "员工编号=" + id);
        }
        return "redirect:/admin/admin";
    }

    /**
     * 打开修改员工页面。
     *
     * <p>先查员工基本信息，再查该员工已分配的角色，填充到 AdminVo 的
     * adminRoleVoList，模板据此回显复选框。</p>
     *
     * @param id    员工编号
     * @param model 页面模型
     * @return 修改员工模板
     */
    @RequestMapping("/update")
    public String update(Integer id, Model model) {
        AdminVo adminVo = id == null ? null : iAdminService.getAdmin(id);
        if (adminVo == null) {
            model.addAttribute("message", "员工不存在或已被删除");
            return "redirect:/admin/admin";
        }
        adminVo.setAdminRoleVoList(iRoleService.getAdminRole(id));
        model.addAttribute("adminVo", adminVo);
        model.addAttribute("currentAdminId", getCurrentAdminId());
        return "admin/update";
    }

    /**
     * 修改员工执行。
     *
     * <p>密码留空代表不修改密码；roles 不传或为空代表清空该员工的全部角色，
     * Service 会先删旧关联再按新勾选重建，修复了历史 BUG。</p>
     *
     * @param adminVo             表单数据
     * @param redirectAttributes  用于跨重定向传递修改结果
     * @return 重定向到员工列表
     */
    @PostMapping("/alter")
    public String alter(@Valid AddAdminVo adminVo, BindingResult bindingResult,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("message", "表单数据不完整");
            return "redirect:/admin/admin";
        }
        if (adminVo.getAdminId() == null) {
            redirectAttributes.addFlashAttribute("message", "员工编号不能为空");
            return "redirect:/admin/admin";
        }
        boolean rolesChanged = Boolean.TRUE.equals(adminVo.getRolesChanged());
        if (!StringUtils.isEmpty(adminVo.getAdminPass())) {
            adminVo.setAdminPass(bCryptPasswordEncoder.encode(adminVo.getAdminPass()));
        }
        iAdminService.putAdminByAdminVo(adminVo);
        Integer currentAdminId = getCurrentAdminId();
        String action = currentAdminId != null && currentAdminId.equals(adminVo.getAdminId())
                && !StringUtils.isEmpty(adminVo.getAdminPass()) ? "修改本人密码" : "修改员工";
        String detail = "员工编号=" + adminVo.getAdminId() + (rolesChanged ? ",角色已调整" : "");
        operateLogService.record("员工管理", action, detail);
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/admin/admin";
    }

    /**
     * 读取当前登录员工编号，未登录或匿名时返回 null
     */
    private Integer getCurrentAdminId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof AdminPO) {
            return ((AdminPO) principal).getAdminId();
        }
        return null;
    }
}
