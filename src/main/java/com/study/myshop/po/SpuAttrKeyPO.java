package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 属性键管理 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpuAttrKeyPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer keyId;
    private String keyName;
    private Integer keyIssku;
    private Integer keyIshigh;

    private Date createTime;

    private Date updateTime;
}
