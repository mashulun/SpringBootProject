package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 客户信息表 customer 对应实体
 *
 * @author msl
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPO implements Serializable {

    private static final long serialVersionUID = 3810294756102938475L;

    /**
     * 客户编号
     */
    private Integer customerId;

    /**
     * 客户姓名
     */
    private String customerName;

    /**
     * 联系电话
     */
    private String customerPhone;

    /**
     * 邮箱
     */
    private String customerEmail;

    /**
     * 地址
     */
    private String customerAddress;

    /**
     * 客户形象图片地址
     */
    private String customerAvatar;

    /**
     * 状态：1正常 0停用
     */
    private Integer customerStatus;

    /**
     * 创建时间
     */
    private Date createTime;
}
