package com.study.myshop.controller;

import com.study.myshop.po.SystemSettingPO;
import com.study.myshop.service.ISystemSettingService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 系统设置 Web 层控制器。 */
@Controller
public class SystemSettingController {

    @Autowired
    private ISystemSettingService systemSettingService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/system/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<SystemSettingPO> pageData = systemSettingService.getSystemSettingPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "system/admin";
    }

    @RequestMapping("/system/add")
    public String add() {
        return "system/add";
    }

    @PostMapping("/system/save")
    public String save(SystemSettingPO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getSettingKey())) {
            redirectAttributes.addFlashAttribute("message", "系统设置名称不能为空");
            return "redirect:/system/add";
        }
        systemSettingService.addSystemSettingInfo(entity);
        operateLogService.record("系统设置", "新增", "系统设置=" + entity.getSettingKey());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/system/admin";
    }

    @PostMapping("/system/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = systemSettingService.removeSystemSettingById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("系统设置", "删除", "编号=" + id);
        }
        return "redirect:/system/admin";
    }

    @RequestMapping("/system/update")
    public String update(Integer id, Model model) {
        Object entity = systemSettingService.getSystemSetting(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/system/admin";
        }
        model.addAttribute("entity", entity);
        return "system/update";
    }

    @PostMapping("/system/alter")
    public String alter(SystemSettingPO entity, RedirectAttributes redirectAttributes) {
        if (entity.getSettingId() == null || StringUtils.isEmpty(entity.getSettingKey())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/system/admin";
        }
        systemSettingService.putSystemSettingByEntity(entity);
        operateLogService.record("系统设置", "修改", "编号=" + entity.getSettingId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/system/admin";
    }
}
