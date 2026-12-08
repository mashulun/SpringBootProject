package com.study.myshop.repository;

import com.study.myshop.po.ReportPO;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 订单统计报表持久层。 */
@Repository
public interface ReportMapper {

    List<ReportPO> selectSpuReport();

    List<ReportPO> selectCategoryReport();

    List<ReportPO> selectBrandReport();
}
