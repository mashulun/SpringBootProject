package com.study.myshop.controller;

import com.study.myshop.po.BrandPO;
import com.study.myshop.service.IBrandService;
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

/** 品牌管理 Web 层控制器。 */
@Controller
public class BrandController {

    @Autowired
    private IBrandService brandService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/brand/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<BrandPO> pageData = brandService.getBrandPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "brand/admin";
    }

    @RequestMapping("/brand/add")
    public String add() {
        return "brand/add";
    }

    @PostMapping("/brand/save")
    public String save(BrandPO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getBrandName())) {
            redirectAttributes.addFlashAttribute("message", "品牌管理名称不能为空");
            return "redirect:/brand/add";
        }
        brandService.addBrandInfo(entity);
        operateLogService.record("品牌管理", "新增", "品牌管理=" + entity.getBrandName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/brand/admin";
    }

    @PostMapping("/brand/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = brandService.removeBrandById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("品牌管理", "删除", "编号=" + id);
        }
        return "redirect:/brand/admin";
    }

    @RequestMapping("/brand/update")
    public String update(Integer id, Model model) {
        Object entity = brandService.getBrand(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/brand/admin";
        }
        model.addAttribute("entity", entity);
        return "brand/update";
    }

    @PostMapping("/brand/alter")
    public String alter(BrandPO entity, RedirectAttributes redirectAttributes) {
        if (entity.getBrandId() == null || StringUtils.isEmpty(entity.getBrandName())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/brand/admin";
        }
        brandService.putBrandByEntity(entity);
        operateLogService.record("品牌管理", "修改", "编号=" + entity.getBrandId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/brand/admin";
    }
}
