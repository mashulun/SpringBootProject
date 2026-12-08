package com.study.myshop.service;

import com.study.myshop.po.WebsitePO;
import com.study.myshop.vo.PageResult;

/** 站点信息 服务接口。 */
public interface IWebsiteService {

    PageResult<WebsitePO> getWebsitePageData(String keyWords, Integer page);

    WebsitePO getWebsite(Integer id);

    void addWebsiteInfo(WebsitePO entity);

    void putWebsiteByEntity(WebsitePO entity);

    Boolean removeWebsiteById(Integer id);
}
