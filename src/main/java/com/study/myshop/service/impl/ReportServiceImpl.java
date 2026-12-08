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
    public List<ReportPO> getSpuReport() {
        return reportMapper.selectSpuReport();
    }

    @Override
    public List<ReportPO> getCategoryReport() {
        return reportMapper.selectCategoryReport();
    }

    @Override
    public List<ReportPO> getBrandReport() {
        return reportMapper.selectBrandReport();
    }
}
