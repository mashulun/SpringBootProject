package com.study.myshop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/** 产品新增/修改表单 VO，同时携带默认 SKU 信息。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddSpuVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long spuId;

    private String spuName;

    private String spuTitle;

    private String spuIntroduction;

    private String spuUnit;

    private Integer spuSketchtype;

    private String spuSketch;

    private String spuSpecs;

    private Integer spuSkutype;

    private Integer spuStatus;

    private Integer spuBrandId;

    private Integer skuId;

    private String skuName;

    private BigDecimal skuPrice;

    private BigDecimal skuOriginalprice;

    private BigDecimal skuCostprice;

    private Integer skuQuantity;

    private Integer skuWarningQuantity;

    private Integer skuMaxQuantity;
}
