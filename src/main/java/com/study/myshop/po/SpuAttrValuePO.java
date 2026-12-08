package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 属性值管理 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpuAttrValuePO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String valueName;
    private Integer valueAttrKeyId;

    private Date createTime;

    private Date updateTime;
}
