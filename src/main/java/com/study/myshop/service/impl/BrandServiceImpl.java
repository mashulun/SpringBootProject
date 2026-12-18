package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.BrandPO;
import com.study.myshop.repository.BrandMapper;
import com.study.myshop.service.IBrandService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 品牌管理 服务实现。 */
@Service
public class BrandServiceImpl implements IBrandService {

    @Resource
    private BrandMapper brandMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<BrandPO> getBrandPageData(String keyWords, Integer page) {
        int count = brandMapper.selectBrandCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<BrandPO> list = brandMapper.selectBrandListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public BrandPO getBrand(Integer id) {
        return brandMapper.selectBrandById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBrandInfo(BrandPO entity) {
        brandMapper.insertBrand(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putBrandByEntity(BrandPO entity) {
        Boolean updated = brandMapper.updateBrandById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeBrandById(Integer id) {
        return brandMapper.deleteBrandById(id);
    }
}
