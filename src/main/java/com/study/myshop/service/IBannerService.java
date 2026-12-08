package com.study.myshop.service;

import com.study.myshop.po.BannerPO;
import com.study.myshop.vo.PageResult;

/** 轮播管理 服务接口。 */
public interface IBannerService {

    PageResult<BannerPO> getBannerPageData(String keyWords, Integer page);

    BannerPO getBanner(Integer id);

    void addBannerInfo(BannerPO entity);

    void putBannerByEntity(BannerPO entity);

    Boolean removeBannerById(Integer id);
}
