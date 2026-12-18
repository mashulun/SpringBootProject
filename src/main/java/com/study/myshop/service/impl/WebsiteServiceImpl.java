package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.WebsitePO;
import com.study.myshop.repository.WebsiteMapper;
import com.study.myshop.service.IWebsiteService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 站点信息 服务实现。 */
@Service
public class WebsiteServiceImpl implements IWebsiteService {

    @Resource
    private WebsiteMapper websiteMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<WebsitePO> getWebsitePageData(String keyWords, Integer page) {
        int count = websiteMapper.selectWebsiteCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<WebsitePO> list = websiteMapper.selectWebsiteListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public WebsitePO getWebsite(Integer id) {
        return websiteMapper.selectWebsiteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addWebsiteInfo(WebsitePO entity) {
        websiteMapper.insertWebsite(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putWebsiteByEntity(WebsitePO entity) {
        Boolean updated = websiteMapper.updateWebsiteById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeWebsiteById(Integer id) {
        return websiteMapper.deleteWebsiteById(id);
    }
}
