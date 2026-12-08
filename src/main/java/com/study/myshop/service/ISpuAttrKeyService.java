package com.study.myshop.service;

import com.study.myshop.po.SpuAttrKeyPO;
import com.study.myshop.vo.PageResult;

/** 属性键管理 服务接口。 */
public interface ISpuAttrKeyService {

    PageResult<SpuAttrKeyPO> getSpuAttrKeyPageData(String keyWords, Integer page);

    SpuAttrKeyPO getSpuAttrKey(Integer id);

    void addSpuAttrKeyInfo(SpuAttrKeyPO entity);

    void putSpuAttrKeyByEntity(SpuAttrKeyPO entity);

    Boolean removeSpuAttrKeyById(Integer id);
}
