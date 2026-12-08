package com.study.myshop.repository;

import com.study.myshop.po.BannerPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 轮播管理 持久层。 */
@Repository
public interface BannerMapper {

    Integer selectBannerCount(@Param("keyWords") String keyWords);

    List<BannerPO> selectBannerListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    BannerPO selectBannerById(@Param("id") Integer id);

    void insertBanner(BannerPO entity);

    Boolean updateBannerById(BannerPO entity);

    Boolean deleteBannerById(@Param("id") Integer id);
}
