package com.study.myshop.repository;

import com.study.myshop.po.CategoryPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 分类管理 持久层。 */
@Repository
public interface CategoryMapper {

    Integer selectCategoryCount(@Param("keyWords") String keyWords);

    List<CategoryPO> selectCategoryListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    CategoryPO selectCategoryById(@Param("id") Integer id);

    void insertCategory(CategoryPO entity);

    Boolean updateCategoryById(CategoryPO entity);

    Boolean deleteCategoryById(@Param("id") Integer id);
}
