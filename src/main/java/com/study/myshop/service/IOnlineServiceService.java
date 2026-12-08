package com.study.myshop.service;

import com.study.myshop.po.OnlineServicePO;
import com.study.myshop.vo.PageResult;

/** 在线客服 服务接口。 */
public interface IOnlineServiceService {

    PageResult<OnlineServicePO> getOnlineServicePageData(String keyWords, Integer page);

    OnlineServicePO getOnlineService(Integer id);

    void addOnlineServiceInfo(OnlineServicePO entity);

    void putOnlineServiceByEntity(OnlineServicePO entity);

    Boolean removeOnlineServiceById(Integer id);
}
