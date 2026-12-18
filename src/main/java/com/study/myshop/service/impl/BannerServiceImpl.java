package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.BannerPO;
import com.study.myshop.repository.BannerMapper;
import com.study.myshop.service.IBannerService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 轮播管理 服务实现。 */
@Service
public class BannerServiceImpl implements IBannerService {

    @Resource
    private BannerMapper bannerMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<BannerPO> getBannerPageData(String keyWords, Integer page) {
        int count = bannerMapper.selectBannerCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<BannerPO> list = bannerMapper.selectBannerListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public BannerPO getBanner(Integer id) {
        return bannerMapper.selectBannerById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBannerInfo(BannerPO entity) {
        bannerMapper.insertBanner(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putBannerByEntity(BannerPO entity) {
        Boolean updated = bannerMapper.updateBannerById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeBannerById(Integer id) {
        return bannerMapper.deleteBannerById(id);
    }
}
