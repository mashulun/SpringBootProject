package com.study.myshop.controller;

import com.study.myshop.service.IRoleService;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.RoleVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 角色身份管理
 * @author msl
 * @version 1.0
 * @create 2023-10-17 16:18
 */
@Controller
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private IRoleService iRoleService;

    /***
     * 角色列表：支持按角色名称检索和分页
     * 对应菜单 /role/admin
     */
    @RequestMapping("/admin")
    public String admin(String keyWords, Integer page, Model model) {
        Map<String, Object> pageData = iRoleService.getRolePageData(keyWords, page);
        model.addAttribute("roleList", pageData.get("roleList"));
        model.addAttribute("page", pageData.get("page"));
        model.addAttribute("allPage", pageData.get("allPage"));
        model.addAttribute("keyWords", pageData.get("keyWords"));
        return "role/admin";
    }

    /***
     * 添加角色页面：把全部权限树交给页面渲染复选框
     */
    @RequestMapping("/add")
    public String add(Model model) {
        RoleVo roleVo = iRoleService.getRole(null);
        model.addAttribute("roleVo", roleVo);
        model.addAttribute("permissionList", roleVo.getPermissionList());
        return "role/add";
    }

    /***
     * 添加角色执行：表单 name="permissions" 的多选框自动封装成 Integer[]
     */
    @RequestMapping("/save")
    public String save(AddRoleVo roleVo) {
        iRoleService.addRoleInfo(roleVo);
        return "redirect:/role/admin";
    }

    /***
     * 删除角色：同时清理员工-角色、角色-权限关联
     */
    @RequestMapping("/delete")
    public String delete(@RequestParam("id") Integer id, Model model) {
        Boolean removed = iRoleService.removeRoleByRoleId(id);
        model.addAttribute("removed", removed ? "删除成功!" : "删除失败!");
        return "redirect:/role/admin";
    }

    /***
     * 修改角色页面：角色信息 + 权限树（已拥有的权限回显为选中）
     */
    @RequestMapping("/update")
    public String update(Integer id, Model model) {
        RoleVo roleVo = iRoleService.getRole(id);
        model.addAttribute("roleVo", roleVo);
        model.addAttribute("permissionList", roleVo.getPermissionList());
        return "role/update";
    }

    /***
     * 修改角色执行：更新角色名称并重新分配权限
     */
    @RequestMapping("/alter")
    public String alter(AddRoleVo roleVo) {
        iRoleService.putRoleByRoleVo(roleVo);
        return "redirect:/role/admin";
    }
}
