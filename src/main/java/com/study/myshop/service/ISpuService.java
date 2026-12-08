package com.study.myshop.service;

import com.study.myshop.po.SpuPO;
import com.study.myshop.vo.AddSpuVo;
import com.study.myshop.vo.PageResult;

/** 产品管理业务接口。 */
public interface ISpuService {

    PageResult<SpuPO> getSpuPageData(String keyWords, Integer page);

    AddSpuVo getSpu(Long spuId);

    void addSpuInfo(AddSpuVo spuVo);

    void putSpuByVo(AddSpuVo spuVo);

    Boolean removeSpuById(Long spuId);
}
