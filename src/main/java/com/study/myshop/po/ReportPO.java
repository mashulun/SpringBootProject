package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/** 报表统计结果。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String itemName;

    private Integer orderCount;

    private Integer saleCount;

    private BigDecimal saleAmount;
}
