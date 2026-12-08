package com.study.myshop.service;

import com.study.myshop.po.ReportPO;

import java.util.List;

/** 报表服务接口。 */
public interface IReportService {

    List<ReportPO> getSpuReport();

    List<ReportPO> getCategoryReport();

    List<ReportPO> getBrandReport();
}
