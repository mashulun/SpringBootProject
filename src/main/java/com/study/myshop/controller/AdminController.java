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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 员工管理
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

    /***
     * 登录页。实际认证由 Spring Security 的 /admin/doLogin 处理
     */
    @RequestMapping(value = "/login")
    public String login(Model model) {
        model.addAttribute("news", "我的项目诞生了!");
        return "admin/login";
    }

    /**
     * 登录提交入口，返回 null 由 Security 过滤器接管
     */
    @RequestMapping(value = "/doLogin")
    public String doLogin(String username, String password) {
        return null;
    }

    /***
     * 员工列表：检索 + 分页
     */
    @RequestMapping(value = "/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<AdminPO> pageData = iAdminService.getAdminPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "admin/admin";
    }

    /***
     * 添加员工页面
     */
    @RequestMapping("/add")
    public String add(Model model) {
        List<RolePO> roleList = iRoleService.getRoleList();
        model.addAttribute("roleList", roleList);
        return "admin/add";
    }

    /***
     * 添加员工执行
     */
    @RequestMapping(value = "/save")
    public String save(AddAdminVo adminVo, RedirectAttributes redirectAttributes) {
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

    /***
     * 删除员工：禁止删除当前登录账号
     */
    @RequestMapping("/delete")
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

    /***
     * 修改员工页面
     */
    @RequestMapping("/update")
    public String update(Integer id, Model model) {
        AdminVo adminVo = iAdminService.getAdmin(id);
        adminVo.setAdminRoleVoList(iRoleService.getAdminRole(id));
        model.addAttribute("adminVo", adminVo);
        return "admin/update";
    }

    /***
     * 修改员工执行。密码为空时不修改密码；角色可不传，表示清空全部角色
     */
    @RequestMapping("/alter")
    public String alter(AddAdminVo adminVo, RedirectAttributes redirectAttributes) {
        if (adminVo.getAdminId() == null) {
            redirectAttributes.addFlashAttribute("message", "员工编号不能为空");
            return "redirect:/admin/admin";
        }
        if (!StringUtils.isEmpty(adminVo.getAdminPass())) {
            adminVo.setAdminPass(bCryptPasswordEncoder.encode(adminVo.getAdminPass()));
        }
        iAdminService.putAdminByAdminVo(adminVo);
        operateLogService.record("员工管理", "修改员工", "员工编号=" + adminVo.getAdminId());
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
