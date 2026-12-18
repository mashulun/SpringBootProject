package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.SpuAttrValuePO;
import com.study.myshop.repository.SpuAttrValueMapper;
import com.study.myshop.service.ISpuAttrValueService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 属性值管理 服务实现。 */
@Service
public class SpuAttrValueServiceImpl implements ISpuAttrValueService {

    @Resource
    private SpuAttrValueMapper spuAttrValueMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<SpuAttrValuePO> getSpuAttrValuePageData(String keyWords, Integer page) {
        int count = spuAttrValueMapper.selectSpuAttrValueCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<SpuAttrValuePO> list = spuAttrValueMapper.selectSpuAttrValueListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public SpuAttrValuePO getSpuAttrValue(Integer id) {
        return spuAttrValueMapper.selectSpuAttrValueById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSpuAttrValueInfo(SpuAttrValuePO entity) {
        spuAttrValueMapper.insertSpuAttrValue(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putSpuAttrValueByEntity(SpuAttrValuePO entity) {
        Boolean updated = spuAttrValueMapper.updateSpuAttrValueById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSpuAttrValueById(Integer id) {
        return spuAttrValueMapper.deleteSpuAttrValueById(id);
    }
}
