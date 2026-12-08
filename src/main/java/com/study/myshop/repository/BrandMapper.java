package com.study.myshop.repository;

import com.study.myshop.po.BrandPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 品牌管理 持久层。 */
@Repository
public interface BrandMapper {

    Integer selectBrandCount(@Param("keyWords") String keyWords);

    List<BrandPO> selectBrandListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    BrandPO selectBrandById(@Param("id") Integer id);

    void insertBrand(BrandPO entity);

    Boolean updateBrandById(BrandPO entity);

    Boolean deleteBrandById(@Param("id") Integer id);

    /** 查询全部品牌，供产品表单下拉框使用。 */
    List<BrandPO> selectAllBrands();
}
