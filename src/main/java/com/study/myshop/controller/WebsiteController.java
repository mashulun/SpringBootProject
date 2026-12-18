package com.study.myshop.controller;

import com.study.myshop.po.WebsitePO;
import com.study.myshop.service.IWebsiteService;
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

/** 站点信息 Web 层控制器。 */
@Controller
public class WebsiteController {

    @Autowired
    private IWebsiteService websiteService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/website/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<WebsitePO> pageData = websiteService.getWebsitePageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "website/admin";
    }

    @RequestMapping("/website/add")
    public String add() {
        return "website/add";
    }

    @PostMapping("/website/save")
    public String save(WebsitePO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getWebsiteName())) {
            redirectAttributes.addFlashAttribute("message", "站点信息名称不能为空");
            return "redirect:/website/add";
        }
        websiteService.addWebsiteInfo(entity);
        operateLogService.record("站点信息", "新增", "站点信息=" + entity.getWebsiteName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/website/admin";
    }

    @PostMapping("/website/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = websiteService.removeWebsiteById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("站点信息", "删除", "编号=" + id);
        }
        return "redirect:/website/admin";
    }

    @RequestMapping("/website/update")
    public String update(Integer id, Model model) {
        Object entity = websiteService.getWebsite(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/website/admin";
        }
        model.addAttribute("entity", entity);
        return "website/update";
    }

    @PostMapping("/website/alter")
    public String alter(WebsitePO entity, RedirectAttributes redirectAttributes) {
        if (entity.getWebsiteId() == null || StringUtils.isEmpty(entity.getWebsiteName())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/website/admin";
        }
        websiteService.putWebsiteByEntity(entity);
        operateLogService.record("站点信息", "修改", "编号=" + entity.getWebsiteId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/website/admin";
    }
}
