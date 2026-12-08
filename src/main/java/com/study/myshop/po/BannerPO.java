package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 轮播管理 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BannerPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer bannerId;
    private String bannerType;
    private String bannerPictureurl;
    private Integer bannerLinkmode;
    private String bannerLinkurl;
    private Integer bannerGoodsid;
    private String bannerGoodsname;
    private Integer bannerCategoryid;
    private String bannerCategoryname;
    private Integer bannerStatus;

    private Date createTime;

    private Date updateTime;
}
