package com.study.myshop.controller;

import com.study.myshop.po.BannerPO;
import com.study.myshop.service.IBannerService;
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

/** 轮播管理 Web 层控制器。 */
@Controller
public class BannerController {

    @Autowired
    private IBannerService bannerService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/banner/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<BannerPO> pageData = bannerService.getBannerPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "banner/admin";
    }

    @RequestMapping("/banner/add")
    public String add() {
        return "banner/add";
    }

    @PostMapping("/banner/save")
    public String save(BannerPO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getBannerType())) {
            redirectAttributes.addFlashAttribute("message", "轮播管理名称不能为空");
            return "redirect:/banner/add";
        }
        bannerService.addBannerInfo(entity);
        operateLogService.record("轮播管理", "新增", "轮播管理=" + entity.getBannerType());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/banner/admin";
    }

    @PostMapping("/banner/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = bannerService.removeBannerById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("轮播管理", "删除", "编号=" + id);
        }
        return "redirect:/banner/admin";
    }

    @RequestMapping("/banner/update")
    public String update(Integer id, Model model) {
        Object entity = bannerService.getBanner(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/banner/admin";
        }
        model.addAttribute("entity", entity);
        return "banner/update";
    }

    @PostMapping("/banner/alter")
    public String alter(BannerPO entity, RedirectAttributes redirectAttributes) {
        if (entity.getBannerId() == null || StringUtils.isEmpty(entity.getBannerType())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/banner/admin";
        }
        bannerService.putBannerByEntity(entity);
        operateLogService.record("轮播管理", "修改", "编号=" + entity.getBannerId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/banner/admin";
    }
}
