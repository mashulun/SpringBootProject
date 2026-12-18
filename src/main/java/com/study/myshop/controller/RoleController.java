package com.study.myshop.controller;

import com.study.myshop.exception.BusinessException;
import com.study.myshop.po.RolePO;
import com.study.myshop.service.IRoleService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.PageResult;
import com.study.myshop.vo.RoleVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

/**
 * 角色管理 Web 层控制器。
 *
 * <p>与员工管理对称：列表/新增/修改/删除六个 URL，全部在数据库注册权限。
 * 角色名称同时是 Spring Security 的 GrantedAuthority，修改名称会影响所有持有该角色的用户。</p>
 *
 * @author msl
 * @version 1.0
 * @create 2023-10-17 16:18
 */
@Controller
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private IRoleService iRoleService;

    @Autowired
    private OperateLogService operateLogService;

    /**
     * 角色列表页：按角色名称检索并分页。
     *
     * @param keyWords 角色名称关键字，可为空
     * @param page     当前页码，可为空
     * @param model    页面模型
     * @return 角色列表模板
     */
    @RequestMapping("/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<RolePO> pageData = iRoleService.getRolePageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "role/admin";
    }

    /**
     * 打开新增角色页面。
     *
     * <p>调用 getRole(null) 获得一份“全部权限且都未选中”的权限树，
     * 页面用递归 fragment 渲染复选框。</p>
     *
     * @param model 页面模型
     * @return 新增角色模板
     */
    @RequestMapping("/add")
    public String add(Model model) {
        RoleVo roleVo = iRoleService.getRole(null);
        model.addAttribute("roleVo", roleVo);
        model.addAttribute("permissionList", roleVo.getPermissionList());
        return "role/add";
    }

    /**
     * 新增角色执行。
     *
     * <p>permissions 为 null 或空数组代表不分配任何权限；
     * Service 会自动补上子权限对应的父权限，保证菜单可见性与 URL 权限一致。</p>
     *
     * @param roleVo             角色表单数据
     * @param redirectAttributes 一次性提示
     * @return 重定向到角色列表或表单页
     */
    @PostMapping("/save")
    public String save(@Valid AddRoleVo roleVo, BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("message", "角色名称不能为空");
            return "redirect:/role/add";
        }
        if (StringUtils.isEmpty(roleVo.getRoleName())) {
            redirectAttributes.addFlashAttribute("message", "角色名称不能为空");
            return "redirect:/role/add";
        }
        iRoleService.addRoleInfo(roleVo);
        operateLogService.record("角色管理", "新增角色", "角色名称=" + roleVo.getRoleName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/role/admin";
    }

    /**
     * 删除角色。
     *
     * <p>业务层会拒绝删除内置角色，以及仍被员工使用的角色；
     * 这里捕获 BusinessException 把原因转成页面提示，避免暴露 500 错误页。</p>
     *
     * @param id                  角色编号
     * @param redirectAttributes  一次性提示
     * @return 重定向到角色列表
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            Boolean removed = iRoleService.removeRoleByRoleId(id);
            redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
            if (removed != null && removed) {
                operateLogService.record("角色管理", "删除角色", "角色编号=" + id);
            }
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }
        return "redirect:/role/admin";
    }

    /**
     * 打开修改角色页面：回显角色名和已分配权限。
     *
     * @param id    角色编号
     * @param model 页面模型
     * @return 修改角色模板
     */
    @RequestMapping("/update")
    public String update(Integer id, Model model) {
        RoleVo roleVo = iRoleService.getRole(id);
        model.addAttribute("roleVo", roleVo);
        model.addAttribute("permissionList", roleVo.getPermissionList());
        return "role/update";
    }

    /**
     * 修改角色执行：更新名称并重建权限关联。
     *
     * @param roleVo             角色表单数据
     * @param redirectAttributes 一次性提示
     * @return 重定向到角色列表
     */
    @PostMapping("/alter")
    public String alter(@Valid AddRoleVo roleVo, BindingResult bindingResult,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("message", "角色名称不能为空");
            return "redirect:/role/admin";
        }
        if (roleVo.getRoleId() == null || StringUtils.isEmpty(roleVo.getRoleName())) {
            redirectAttributes.addFlashAttribute("message", "角色编号和名称不能为空");
            return "redirect:/role/admin";
        }
        iRoleService.putRoleByRoleVo(roleVo);
        operateLogService.record("角色管理", "修改角色",
                "角色编号=" + roleVo.getRoleId() + ",名称=" + roleVo.getRoleName());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/role/admin";
    }
}
