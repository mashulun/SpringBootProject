package com.study.myshop.repository;

import com.study.myshop.po.SystemSettingPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 系统设置 持久层。 */
@Repository
public interface SystemSettingMapper {

    Integer selectSystemSettingCount(@Param("keyWords") String keyWords);

    List<SystemSettingPO> selectSystemSettingListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    SystemSettingPO selectSystemSettingById(@Param("id") Integer id);

    void insertSystemSetting(SystemSettingPO entity);

    Boolean updateSystemSettingById(SystemSettingPO entity);

    Boolean deleteSystemSettingById(@Param("id") Integer id);
}
