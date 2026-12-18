package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.SpuAttrKeyPO;
import com.study.myshop.repository.SpuAttrKeyMapper;
import com.study.myshop.service.ISpuAttrKeyService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 属性键管理 服务实现。 */
@Service
public class SpuAttrKeyServiceImpl implements ISpuAttrKeyService {

    @Resource
    private SpuAttrKeyMapper spuAttrKeyMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<SpuAttrKeyPO> getSpuAttrKeyPageData(String keyWords, Integer page) {
        int count = spuAttrKeyMapper.selectSpuAttrKeyCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<SpuAttrKeyPO> list = spuAttrKeyMapper.selectSpuAttrKeyListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public SpuAttrKeyPO getSpuAttrKey(Integer id) {
        return spuAttrKeyMapper.selectSpuAttrKeyById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSpuAttrKeyInfo(SpuAttrKeyPO entity) {
        spuAttrKeyMapper.insertSpuAttrKey(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putSpuAttrKeyByEntity(SpuAttrKeyPO entity) {
        Boolean updated = spuAttrKeyMapper.updateSpuAttrKeyById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSpuAttrKeyById(Integer id) {
        return spuAttrKeyMapper.deleteSpuAttrKeyById(id);
    }
}
