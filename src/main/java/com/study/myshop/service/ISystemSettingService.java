package com.study.myshop.service;

import com.study.myshop.po.SystemSettingPO;
import com.study.myshop.vo.PageResult;

/** 系统设置 服务接口。 */
public interface ISystemSettingService {

    PageResult<SystemSettingPO> getSystemSettingPageData(String keyWords, Integer page);

    SystemSettingPO getSystemSetting(Integer id);

    void addSystemSettingInfo(SystemSettingPO entity);

    void putSystemSettingByEntity(SystemSettingPO entity);

    Boolean removeSystemSettingById(Integer id);
}
