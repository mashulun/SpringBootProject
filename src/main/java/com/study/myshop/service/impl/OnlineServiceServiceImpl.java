package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.OnlineServicePO;
import com.study.myshop.repository.OnlineServiceMapper;
import com.study.myshop.service.IOnlineServiceService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 在线客服 服务实现。 */
@Service
public class OnlineServiceServiceImpl implements IOnlineServiceService {

    @Resource
    private OnlineServiceMapper onlineServiceMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<OnlineServicePO> getOnlineServicePageData(String keyWords, Integer page) {
        int count = onlineServiceMapper.selectOnlineServiceCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<OnlineServicePO> list = onlineServiceMapper.selectOnlineServiceListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public OnlineServicePO getOnlineService(Integer id) {
        return onlineServiceMapper.selectOnlineServiceById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOnlineServiceInfo(OnlineServicePO entity) {
        onlineServiceMapper.insertOnlineService(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putOnlineServiceByEntity(OnlineServicePO entity) {
        Boolean updated = onlineServiceMapper.updateOnlineServiceById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeOnlineServiceById(Integer id) {
        return onlineServiceMapper.deleteOnlineServiceById(id);
    }
}
