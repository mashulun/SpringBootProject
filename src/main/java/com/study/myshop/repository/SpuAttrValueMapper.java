package com.study.myshop.repository;

import com.study.myshop.po.SpuAttrValuePO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 属性值管理 持久层。 */
@Repository
public interface SpuAttrValueMapper {

    Integer selectSpuAttrValueCount(@Param("keyWords") String keyWords);

    List<SpuAttrValuePO> selectSpuAttrValueListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    SpuAttrValuePO selectSpuAttrValueById(@Param("id") Integer id);

    void insertSpuAttrValue(SpuAttrValuePO entity);

    Boolean updateSpuAttrValueById(SpuAttrValuePO entity);

    Boolean deleteSpuAttrValueById(@Param("id") Integer id);
}
