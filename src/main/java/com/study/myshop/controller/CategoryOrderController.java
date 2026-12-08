package com.study.myshop.controller;

import com.study.myshop.service.IReportService;
import com.study.myshop.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/** 分类报表。 */
@Controller
public class CategoryOrderController {

    @Autowired
    private IReportService reportService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/categoryorder/admin")
    public String admin(Model model) {
        model.addAttribute("title", "分类报表");
        model.addAttribute("reportList", reportService.getCategoryReport());
        operateLogService.record("订单管理", "查看报表", "分类报表");
        return "report/admin";
    }
}
