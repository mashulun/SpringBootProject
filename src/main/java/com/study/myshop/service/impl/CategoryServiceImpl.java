package com.study.myshop.service.impl;

import com.study.myshop.exception.BusinessException;

import com.study.myshop.po.CategoryPO;
import com.study.myshop.repository.CategoryMapper;
import com.study.myshop.service.ICategoryService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/** 分类管理 服务实现。 */
@Service
public class CategoryServiceImpl implements ICategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    @Value("${myshop.page.size:20}")
    private int pageSize;

    @Override
    public PageResult<CategoryPO> getCategoryPageData(String keyWords, Integer page) {
        int count = categoryMapper.selectCategoryCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);
        List<CategoryPO> list = categoryMapper.selectCategoryListByPage(keyWords, offset, pageSize);
        return new PageResult<>(list, current, allPage, pageSize, keyWords);
    }

    @Override
    public CategoryPO getCategory(Integer id) {
        return categoryMapper.selectCategoryById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCategoryInfo(CategoryPO entity) {
        categoryMapper.insertCategory(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putCategoryByEntity(CategoryPO entity) {
        Boolean updated = categoryMapper.updateCategoryById(entity);
        if (updated == null || !updated) {
            throw new BusinessException("UPDATE_FAILED", "修改失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeCategoryById(Integer id) {
        return categoryMapper.deleteCategoryById(id);
    }
}
