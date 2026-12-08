package com.study.myshop.repository;

import com.study.myshop.po.SkuPO;
import com.study.myshop.po.SpuPO;
import com.study.myshop.vo.AddSpuVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 产品 SPU/SKU 持久层。 */
@Repository
public interface SpuMapper {

    Integer selectSpuCount(@Param("keyWords") String keyWords);

    List<SpuPO> selectSpuListByPage(@Param("keyWords") String keyWords,
                                    @Param("offset") Integer offset,
                                    @Param("rows") Integer rows);

    SpuPO selectSpuById(@Param("spuId") Long spuId);

    SkuPO selectSkuBySpuId(@Param("spuId") Long spuId);

    void insertSpu(@Param("spuVo") AddSpuVo spuVo);

    void insertSku(@Param("spuVo") AddSpuVo spuVo);

    Boolean updateSpuById(@Param("spuVo") AddSpuVo spuVo);

    Boolean updateSkuById(@Param("spuVo") AddSpuVo spuVo);

    Boolean deleteSkuBySpuId(@Param("spuId") Long spuId);

    Boolean deleteSpuById(@Param("spuId") Long spuId);
}
