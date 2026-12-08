package com.study.myshop.repository;

import com.study.myshop.po.OnlineServicePO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 在线客服 持久层。 */
@Repository
public interface OnlineServiceMapper {

    Integer selectOnlineServiceCount(@Param("keyWords") String keyWords);

    List<OnlineServicePO> selectOnlineServiceListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    OnlineServicePO selectOnlineServiceById(@Param("id") Integer id);

    void insertOnlineService(OnlineServicePO entity);

    Boolean updateOnlineServiceById(OnlineServicePO entity);

    Boolean deleteOnlineServiceById(@Param("id") Integer id);
}
