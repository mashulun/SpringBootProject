package com.study.myshop.controller;

import com.study.myshop.po.SpuAttrValuePO;
import com.study.myshop.service.ISpuAttrValueService;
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

/** 属性值管理 Web 层控制器。 */
@Controller
public class SpuAttrValueController {

    @Autowired
    private ISpuAttrValueService spuAttrValueService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/spuattrvalue/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<SpuAttrValuePO> pageData = spuAttrValueService.getSpuAttrValuePageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "spuattrvalue/admin";
    }

    @RequestMapping("/spuattrvalue/add")
    public String add() {
        return "spuattrvalue/add";
    }

    @PostMapping("/attr/save")
    public String save(SpuAttrValuePO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getValueName()) || entity.getValueAttrKeyId() == null) {
            redirectAttributes.addFlashAttribute("message", "属性值名称和属性键ID不能为空");
            return "redirect:/spuattrvalue/add";
        }
        spuAttrValueService.addSpuAttrValueInfo(entity);
        operateLogService.record("属性值管理", "新增", "属性值管理=" + entity.getValueName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/spuattrvalue/admin";
    }

    @PostMapping("/spuattrvalue/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = spuAttrValueService.removeSpuAttrValueById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("属性值管理", "删除", "编号=" + id);
        }
        return "redirect:/spuattrvalue/admin";
    }

    @RequestMapping("/spuattrvalue/update")
    public String update(Integer id, Model model) {
        Object entity = spuAttrValueService.getSpuAttrValue(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/spuattrvalue/admin";
        }
        model.addAttribute("entity", entity);
        return "spuattrvalue/update";
    }

    @PostMapping("/attr/alter")
    public String alter(SpuAttrValuePO entity, RedirectAttributes redirectAttributes) {
        if (entity.getId() == null || StringUtils.isEmpty(entity.getValueName()) || entity.getValueAttrKeyId() == null) {
            redirectAttributes.addFlashAttribute("message", "编号、属性值名称和属性键ID不能为空");
            return "redirect:/spuattrvalue/admin";
        }
        spuAttrValueService.putSpuAttrValueByEntity(entity);
        operateLogService.record("属性值管理", "修改", "编号=" + entity.getId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/spuattrvalue/admin";
    }
}
