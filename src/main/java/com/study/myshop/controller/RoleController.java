package com.study.myshop.controller;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 角色管理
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

    /***
     * 角色列表：检索 + 分页
     */
    @RequestMapping("/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<RolePO> pageData = iRoleService.getRolePageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "role/admin";
    }

    /***
     * 添加角色页面
     */
    @RequestMapping("/add")
    public String add(Model model) {
        RoleVo roleVo = iRoleService.getRole(null);
        model.addAttribute("roleVo", roleVo);
        model.addAttribute("permissionList", roleVo.getPermissionList());
        return "role/add";
    }

    /***
     * 添加角色执行
     */
    @RequestMapping("/save")
    public String save(AddRoleVo roleVo, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(roleVo.getRoleName())) {
            redirectAttributes.addFlashAttribute("message", "角色名称不能为空");
            return "redirect:/role/add";
        }
        iRoleService.addRoleInfo(roleVo);
        operateLogService.record("角色管理", "新增角色", "角色名称=" + roleVo.getRoleName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/role/admin";
    }

    /***
     * 删除角色：内置角色或仍有员工关联时由业务层拒绝
     */
    @RequestMapping("/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            Boolean removed = iRoleService.removeRoleByRoleId(id);
            redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
            if (removed != null && removed) {
                operateLogService.record("角色管理", "删除角色", "角色编号=" + id);
            }
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }
        return "redirect:/role/admin";
    }

    /***
     * 修改角色页面
     */
    @RequestMapping("/update")
    public String update(Integer id, Model model) {
        RoleVo roleVo = iRoleService.getRole(id);
        model.addAttribute("roleVo", roleVo);
        model.addAttribute("permissionList", roleVo.getPermissionList());
        return "role/update";
    }

    /***
     * 修改角色执行
     */
    @RequestMapping("/alter")
    public String alter(AddRoleVo roleVo, RedirectAttributes redirectAttributes) {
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
