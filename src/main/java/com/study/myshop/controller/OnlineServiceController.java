package com.study.myshop.controller;

import com.study.myshop.po.OnlineServicePO;
import com.study.myshop.service.IOnlineServiceService;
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

/** 在线客服 Web 层控制器。 */
@Controller
public class OnlineServiceController {

    @Autowired
    private IOnlineServiceService onlineServiceService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/service/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<OnlineServicePO> pageData = onlineServiceService.getOnlineServicePageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "service/admin";
    }

    @RequestMapping("/service/add")
    public String add() {
        return "service/add";
    }

    @PostMapping("/service/save")
    public String save(OnlineServicePO entity, RedirectAttributes redirectAttributes) {
        if (StringUtils.isEmpty(entity.getServiceName())) {
            redirectAttributes.addFlashAttribute("message", "在线客服名称不能为空");
            return "redirect:/service/add";
        }
        onlineServiceService.addOnlineServiceInfo(entity);
        operateLogService.record("在线客服", "新增", "在线客服=" + entity.getServiceName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/service/admin";
    }

    @PostMapping("/service/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = onlineServiceService.removeOnlineServiceById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("在线客服", "删除", "编号=" + id);
        }
        return "redirect:/service/admin";
    }

    @RequestMapping("/service/update")
    public String update(Integer id, Model model) {
        Object entity = onlineServiceService.getOnlineService(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/service/admin";
        }
        model.addAttribute("entity", entity);
        return "service/update";
    }

    @PostMapping("/service/alter")
    public String alter(OnlineServicePO entity, RedirectAttributes redirectAttributes) {
        if (entity.getServiceId() == null || StringUtils.isEmpty(entity.getServiceName())) {
            redirectAttributes.addFlashAttribute("message", "编号和名称不能为空");
            return "redirect:/service/admin";
        }
        onlineServiceService.putOnlineServiceByEntity(entity);
        operateLogService.record("在线客服", "修改", "编号=" + entity.getServiceId());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/service/admin";
    }
}
