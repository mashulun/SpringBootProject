package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.SystemSettingPO;
import com.study.myshop.repository.SystemSettingMapper;
import com.study.myshop.service.ISystemSettingService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 系统设置 服务实现。 */
@Service
public class SystemSettingServiceImpl implements ISystemSettingService {

    @Resource
    private SystemSettingMapper systemSettingMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<SystemSettingPO> getSystemSettingPageData(String keyWords, Integer page) {
        int count = systemSettingMapper.selectSystemSettingCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<SystemSettingPO> list = systemSettingMapper.selectSystemSettingListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public SystemSettingPO getSystemSetting(Integer id) {
        return systemSettingMapper.selectSystemSettingById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSystemSettingInfo(SystemSettingPO entity) {
        systemSettingMapper.insertSystemSetting(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putSystemSettingByEntity(SystemSettingPO entity) {
        Boolean updated = systemSettingMapper.updateSystemSettingById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSystemSettingById(Integer id) {
        return systemSettingMapper.deleteSystemSettingById(id);
    }
}
