package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/** 分类管理 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer cateId;
    private String cateName;
    private Integer cateSort;
    private String cateChannel;
    private Integer cateParentid;

    private Date createTime;

    private Date updateTime;
}
