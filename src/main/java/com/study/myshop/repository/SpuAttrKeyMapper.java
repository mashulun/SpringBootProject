package com.study.myshop.repository;

import com.study.myshop.po.SpuAttrKeyPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 属性键管理 持久层。 */
@Repository
public interface SpuAttrKeyMapper {

    Integer selectSpuAttrKeyCount(@Param("keyWords") String keyWords);

    List<SpuAttrKeyPO> selectSpuAttrKeyListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    SpuAttrKeyPO selectSpuAttrKeyById(@Param("id") Integer id);

    void insertSpuAttrKey(SpuAttrKeyPO entity);

    Boolean updateSpuAttrKeyById(SpuAttrKeyPO entity);

    Boolean deleteSpuAttrKeyById(@Param("id") Integer id);
}
