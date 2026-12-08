package com.study.myshop.service;

import com.study.myshop.po.BrandPO;
import com.study.myshop.vo.PageResult;

/** 品牌管理 服务接口。 */
public interface IBrandService {

    PageResult<BrandPO> getBrandPageData(String keyWords, Integer page);

    BrandPO getBrand(Integer id);

    void addBrandInfo(BrandPO entity);

    void putBrandByEntity(BrandPO entity);

    Boolean removeBrandById(Integer id);
}
