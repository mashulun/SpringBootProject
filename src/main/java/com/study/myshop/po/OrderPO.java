package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** 订单主表 order 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String orderNo;

    private Integer orderStatus;

    private BigDecimal orderSpuamount;

    private BigDecimal orderExpressfee;

    private BigDecimal orderTotalamount;

    private BigDecimal orderDiscountamount;

    private BigDecimal orderPayamount;

    private Integer orderPaymode;

    private Integer orderPayplatform;

    private String orderIpaddress;

    private String orderPaymentno;

    private String orderRemark;

    private Date createtime;

    private Date updatetime;

    private Integer orderUserId;
}
