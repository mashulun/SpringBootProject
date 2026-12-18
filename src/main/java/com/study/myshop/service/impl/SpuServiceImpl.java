package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.SkuPO;
import com.study.myshop.po.SpuPO;
import com.study.myshop.repository.SpuMapper;
import com.study.myshop.service.ISpuService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.AddSpuVo;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 产品管理业务实现，新增产品时同时创建一个默认 SKU。 */
@Service
public class SpuServiceImpl implements ISpuService {

    @Resource
    private SpuMapper spuMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<SpuPO> getSpuPageData(String keyWords, Integer page) {
        int count = spuMapper.selectSpuCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<SpuPO> list = spuMapper.selectSpuListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public AddSpuVo getSpu(Long spuId) {
        SpuPO spu = spuMapper.selectSpuById(spuId);
        if (spu == null) {
            return null;
        }
        AddSpuVo vo = new AddSpuVo();
        vo.setSpuId(spu.getSpuId());
        vo.setSpuName(spu.getSpuName());
        vo.setSpuTitle(spu.getSpuTitle());
        vo.setSpuIntroduction(spu.getSpuIntroduction());
        vo.setSpuUnit(spu.getSpuUnit());
        vo.setSpuSketchtype(spu.getSpuSketchtype());
        vo.setSpuSketch(spu.getSpuSketch());
        vo.setSpuSpecs(spu.getSpuSpecs());
        vo.setSpuSkutype(spu.getSpuSkutype());
        vo.setSpuStatus(spu.getSpuStatus());
        vo.setSpuBrandId(spu.getSpuBrandId());

        SkuPO sku = spuMapper.selectSkuBySpuId(spuId);
        if (sku != null) {
            vo.setSkuId(sku.getSkuId());
            vo.setSkuName(sku.getSkuName());
            vo.setSkuPrice(sku.getSkuPrice());
            vo.setSkuOriginalprice(sku.getSkuOriginalprice());
            vo.setSkuCostprice(sku.getSkuCostprice());
            vo.setSkuQuantity(sku.getSkuQuantity());
            vo.setSkuWarningQuantity(sku.getSkuWarningQuantity());
            vo.setSkuMaxQuantity(sku.getSkuMaxQuantity());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSpuInfo(AddSpuVo spuVo) {
        if (spuVo.getSpuStatus() == null) {
            spuVo.setSpuStatus(0);
        }
        if (spuVo.getSpuSketchtype() == null) {
            spuVo.setSpuSketchtype(0);
        }
        if (spuVo.getSpuSkutype() == null) {
            spuVo.setSpuSkutype(1);
        }
        spuMapper.insertSpu(spuVo);
        spuMapper.insertSku(spuVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putSpuByVo(AddSpuVo spuVo) {
        Boolean updated = spuMapper.updateSpuById(spuVo);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，商品不存在或已被删除");
        }
        if (spuVo.getSkuId() != null) {
            Boolean skuUpdated = spuMapper.updateSkuById(spuVo);
            if (skuUpdated == null || !skuUpdated) {
                throw new BusinessException("UPDATE_FAILED", "修改失败，SKU不存在或已被删除");
            }
        } else {
            spuMapper.insertSku(spuVo);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSpuById(Long spuId) {
        spuMapper.deleteSkuBySpuId(spuId);
        return spuMapper.deleteSpuById(spuId);
    }
}
