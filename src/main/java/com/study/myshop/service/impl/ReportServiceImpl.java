package com.study.myshop.service.impl;

import com.study.myshop.po.ReportPO;
import com.study.myshop.repository.ReportMapper;
import com.study.myshop.service.IReportService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/** 报表服务实现。 */
@Service
public class ReportServiceImpl implements IReportService {

    @Resource
    private ReportMapper reportMapper;

    @Override
    public List<ReportPO> getSpuReport(String startDate, String endDate) {
        return reportMapper.selectSpuReport(startDate, endDate);
    }

    @Override
    public List<ReportPO> getCategoryReport(String startDate, String endDate) {
        return reportMapper.selectCategoryReport(startDate, endDate);
    }

    @Override
    public List<ReportPO> getBrandReport(String startDate, String endDate) {
        return reportMapper.selectBrandReport(startDate, endDate);
    }
}
