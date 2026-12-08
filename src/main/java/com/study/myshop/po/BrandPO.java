package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 品牌管理 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer brandId;
    private String brandName;
    private String brandIntroduction;
    private String brandLogourl;
    private Integer sortno;

    private Date createTime;

    private Date updateTime;
}
