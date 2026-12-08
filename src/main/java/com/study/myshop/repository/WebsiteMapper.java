package com.study.myshop.repository;

import com.study.myshop.po.WebsitePO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 站点信息 持久层。 */
@Repository
public interface WebsiteMapper {

    Integer selectWebsiteCount(@Param("keyWords") String keyWords);

    List<WebsitePO> selectWebsiteListByPage(@Param("keyWords") String keyWords,
                                            @Param("offset") Integer offset,
                                            @Param("rows") Integer rows);

    WebsitePO selectWebsiteById(@Param("id") Integer id);

    void insertWebsite(WebsitePO entity);

    Boolean updateWebsiteById(WebsitePO entity);

    Boolean deleteWebsiteById(@Param("id") Integer id);
}
