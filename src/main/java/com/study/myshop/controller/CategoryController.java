package com.study.myshop.controller;

import com.study.myshop.po.CategoryPO;
import com.study.myshop.service.ICategoryService;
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

/** 分类管理 Web 层控制器。 */
@Controller
public class CategoryController {

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/category/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<CategoryPO> pageData = categoryService.getCategoryPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "category/admin";
    }

    @RequestMapping("/category/add")
    public String add() {
        return "category/add";
    }

    @PostMapping("/category/save")
    public String save(CategoryPO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getCateName())) {
            redirectAttributes.addFlashAttribute("message", "分类管理名称不能为空");
            return "redirect:/category/add";
        }
        categoryService.addCategoryInfo(entity);
        operateLogService.record("分类管理", "新增", "分类管理=" + entity.getCateName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/category/admin";
    }

    @PostMapping("/category/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = categoryService.removeCategoryById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("分类管理", "删除", "编号=" + id);
        }
        return "redirect:/category/admin";
    }

    @RequestMapping("/category/update")
    public String update(Integer id, Model model) {
        Object entity = categoryService.getCategory(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/category/admin";
        }
        model.addAttribute("entity", entity);
        return "category/update";
    }

    @PostMapping("/category/alter")
    public String alter(CategoryPO entity, RedirectAttributes redirectAttributes) {
        if (entity.getCateId() == null || StringUtils.isEmpty(entity.getCateName())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/category/admin";
        }
        categoryService.putCategoryByEntity(entity);
        operateLogService.record("分类管理", "修改", "编号=" + entity.getCateId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/category/admin";
    }
}
