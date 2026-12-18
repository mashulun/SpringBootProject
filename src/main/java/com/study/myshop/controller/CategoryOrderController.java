package com.study.myshop.controller;

import com.study.myshop.service.IReportService;
import com.study.myshop.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** 分类报表。 */
@Controller
public class CategoryOrderController {

    @Autowired
    private IReportService reportService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/categoryorder/admin")
    public String admin(@RequestParam(required = false) String startDate,
                        @RequestParam(required = false) String endDate, Model model) {
        model.addAttribute("title", "分类报表");
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("reportList", reportService.getCategoryReport(startDate, endDate));
        operateLogService.record("订单管理", "查看报表", "分类报表 " + startDate + " ~ " + endDate);
        return "report/admin";
    }
}
