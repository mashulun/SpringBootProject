package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 商品 SPU 表 spu 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpuPO implements Serializable {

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

    private Date createtime;

    private Date updatetime;

    private Integer spuBrandId;
}
