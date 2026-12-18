package com.study.myshop.controller;

import com.study.myshop.po.SpuAttrKeyPO;
import com.study.myshop.service.ISpuAttrKeyService;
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

/** 属性键管理 Web 层控制器。 */
@Controller
public class SpuAttrKeyController {

    @Autowired
    private ISpuAttrKeyService spuAttrKeyService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/spuattrkey/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<SpuAttrKeyPO> pageData = spuAttrKeyService.getSpuAttrKeyPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "spuattrkey/admin";
    }

    @RequestMapping("/spuattrkey/add")
    public String add() {
        return "spuattrkey/add";
    }

    @PostMapping("/spuattrkey/save")
    public String save(SpuAttrKeyPO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getKeyName())) {
            redirectAttributes.addFlashAttribute("message", "属性键管理名称不能为空");
            return "redirect:/spuattrkey/add";
        }
        spuAttrKeyService.addSpuAttrKeyInfo(entity);
        operateLogService.record("属性键管理", "新增", "属性键管理=" + entity.getKeyName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/spuattrkey/admin";
    }

    @PostMapping("/spuattrkey/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = spuAttrKeyService.removeSpuAttrKeyById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("属性键管理", "删除", "编号=" + id);
        }
        return "redirect:/spuattrkey/admin";
    }

    @RequestMapping("/spuattrkey/update")
    public String update(Integer id, Model model) {
        Object entity = spuAttrKeyService.getSpuAttrKey(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/spuattrkey/admin";
        }
        model.addAttribute("entity", entity);
        return "spuattrkey/update";
    }

    @PostMapping("/spuattrkey/alter")
    public String alter(SpuAttrKeyPO entity, RedirectAttributes redirectAttributes) {
        if (entity.getKeyId() == null || StringUtils.isEmpty(entity.getKeyName())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/spuattrkey/admin";
        }
        spuAttrKeyService.putSpuAttrKeyByEntity(entity);
        operateLogService.record("属性键管理", "修改", "编号=" + entity.getKeyId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/spuattrkey/admin";
    }
}
