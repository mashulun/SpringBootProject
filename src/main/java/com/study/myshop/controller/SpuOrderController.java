package com.study.myshop.controller;

import com.study.myshop.service.IReportService;
import com.study.myshop.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/** 产品报表。 */
@Controller
public class SpuOrderController {

    @Autowired
    private IReportService reportService;

    @Autowired
    private OperateLogService operateLogService;

    @RequestMapping("/spuorder/admin")
    public String admin(Model model) {
        model.addAttribute("title", "产品报表");
        model.addAttribute("reportList", reportService.getSpuReport());
        operateLogService.record("订单管理", "查看报表", "产品报表");
        return "report/admin";
    }
}
