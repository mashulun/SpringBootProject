package com.study.myshop.controller;

import com.study.myshop.po.SpuPO;
import com.study.myshop.repository.BrandMapper;
import com.study.myshop.service.ISpuService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.AddSpuVo;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 产品管理控制器。 */
@Controller
public class SpuController {

    @Autowired
    private ISpuService spuService;

    @Autowired
    private OperateLogService operateLogService;

    @Autowired
    private BrandMapper brandMapper;

    @RequestMapping("/spu/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<SpuPO> pageData = spuService.getSpuPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "spu/admin";
    }

    @RequestMapping("/spu/add")
    public String add(Model model) {
        model.addAttribute("brandList", brandMapper.selectAllBrands());
        return "spu/add";
    }

    @PostMapping("/spu/save")
    public String save(AddSpuVo spuVo, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(spuVo.getSpuName())) {
            redirectAttributes.addFlashAttribute("message", "商品名称不能为空");
            return "redirect:/spu/add";
        }
        spuService.addSpuInfo(spuVo);
        operateLogService.record("产品管理", "新增", "商品名称=" + spuVo.getSpuName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/spu/admin";
    }

    @PostMapping("/spu/delete")
    public String delete(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        Boolean removed = spuService.removeSpuById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("产品管理", "删除", "商品编号=" + id);
        }
        return "redirect:/spu/admin";
    }

    @RequestMapping("/spu/update")
    public String update(@RequestParam("id") Long id, Model model) {
        Object entity = spuService.getSpu(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/spu/admin";
        }
        model.addAttribute("spu", entity);
        model.addAttribute("brandList", brandMapper.selectAllBrands());
        return "spu/update";
    }

    @PostMapping("/spu/alter")
    public String alter(AddSpuVo spuVo, RedirectAttributes redirectAttributes) {
        if (spuVo.getSpuId() == null || StringUtils.isEmpty(spuVo.getSpuName())) {
            redirectAttributes.addFlashAttribute("message", "商品编号和名称不能为空");
            return "redirect:/spu/admin";
        }
        spuService.putSpuByVo(spuVo);
        operateLogService.record("产品管理", "修改", "商品编号=" + spuVo.getSpuId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/spu/admin";
    }
}
