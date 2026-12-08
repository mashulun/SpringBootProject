package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 站点信息 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebsitePO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer websiteId;
    private String websiteName;
    private String websiteLogo;
    private String websiteKeywords;
    private String websiteDescription;
    private String websitePhone;
    private String websiteEmail;
    private String websiteAddress;

    private Date createTime;

    private Date updateTime;
}
