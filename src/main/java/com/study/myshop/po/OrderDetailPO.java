package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** 订单明细表 order_details 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String odtailsName;

    private String odtailsThumburl;

    private BigDecimal odtailsPrice;

    private Integer odtailsCount;

    private BigDecimal odtailsAmount;

    private Integer odtailsScorestatus;

    private Double odtailsScore;

    private String odtailsComment;

    private String odtailsPhotourls;

    private Date createtime;

    private Date updatetime;

    private Integer odtailsOrdernoId;

    private String odtailsSku;

    private Integer odtailsSpuId;
}
