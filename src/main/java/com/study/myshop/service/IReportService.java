package com.study.myshop.service;

import com.study.myshop.po.ReportPO;

import java.util.List;

/** 报表服务接口。 */
public interface IReportService {

    List<ReportPO> getSpuReport(String startDate, String endDate);

    List<ReportPO> getCategoryReport(String startDate, String endDate);

    List<ReportPO> getBrandReport(String startDate, String endDate);
}
