package com.study.myshop.service;

import com.study.myshop.po.CategoryPO;
import com.study.myshop.vo.PageResult;

/** 分类管理 服务接口。 */
public interface ICategoryService {

    PageResult<CategoryPO> getCategoryPageData(String keyWords, Integer page);

    CategoryPO getCategory(Integer id);

    void addCategoryInfo(CategoryPO entity);

    void putCategoryByEntity(CategoryPO entity);

    Boolean removeCategoryById(Integer id);
}
