package com.study.myshop.service;

import com.study.myshop.po.SpuAttrValuePO;
import com.study.myshop.vo.PageResult;

/** 属性值管理 服务接口。 */
public interface ISpuAttrValueService {

    PageResult<SpuAttrValuePO> getSpuAttrValuePageData(String keyWords, Integer page);

    SpuAttrValuePO getSpuAttrValue(Integer id);

    void addSpuAttrValueInfo(SpuAttrValuePO entity);

    void putSpuAttrValueByEntity(SpuAttrValuePO entity);

    Boolean removeSpuAttrValueById(Integer id);
}
