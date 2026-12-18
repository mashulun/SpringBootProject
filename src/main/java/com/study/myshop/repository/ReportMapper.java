package com.study.myshop.repository;

import com.study.myshop.po.ReportPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 订单统计报表持久层。 */
@Repository
public interface ReportMapper {

    List<ReportPO> selectSpuReport(@Param("startDate") String startDate,
                                   @Param("endDate") String endDate);

    List<ReportPO> selectCategoryReport(@Param("startDate") String startDate,
                                        @Param("endDate") String endDate);

    List<ReportPO> selectBrandReport(@Param("startDate") String startDate,
                                     @Param("endDate") String endDate);
}
