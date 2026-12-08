package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 在线客服 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OnlineServicePO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer serviceId;
    private String serviceName;
    private String serviceQq;
    private String servicePhone;
    private Integer serviceStatus;

    private Date createTime;

    private Date updateTime;
}
