package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 系统设置 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemSettingPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer settingId;
    private String settingKey;
    private String settingValue;
    private String settingDesc;

    private Date createTime;

    private Date updateTime;
}
