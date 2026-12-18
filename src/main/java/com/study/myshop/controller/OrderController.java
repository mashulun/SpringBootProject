package com.study.myshop.controller;

import com.study.myshop.po.OrderDetailPO;
import com.study.myshop.po.OrderPO;
import com.study.myshop.service.IOrderService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** 订单信息控制器。 */
@Controller
public class OrderController {

    @Autowired
    private IOrderService orderService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/order/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<OrderPO> pageData = orderService.getOrderPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "order/admin";
    }

    @RequestMapping("/order/update")
    public String update(@RequestParam("id") Integer id, Model model) {
        Object entity = orderService.getOrder(id);
        if (entity == null) {
            model.addAttribute("message", "记录不存在或已被删除");
            return "redirect:/order/admin";
        }
        model.addAttribute("order", entity);
        List<OrderDetailPO> details = orderService.getOrderDetails(id);
        model.addAttribute("details", details);
        return "order/update";
    }

    @PostMapping("/order/alter")
    public String alter(Integer id, Integer orderStatus, RedirectAttributes redirectAttributes) {
        if (id == null || orderStatus == null) {
            redirectAttributes.addFlashAttribute("message", "订单编号和状态不能为空");
            return "redirect:/order/admin";
        }
        Boolean updated = orderService.changeOrderStatus(id, orderStatus);
        if (updated != null && updated) {
            operateLogService.record("订单管理", "修改状态", "订单编号=" + id + ",状态=" + orderStatus);
        }
        redirectAttributes.addFlashAttribute("message", updated ? "修改成功" : "修改失败");
        return "redirect:/order/admin";
    }
}
